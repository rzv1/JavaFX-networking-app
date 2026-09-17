package server;

import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import persistence.participant.ParticipantRepo;
import persistence.race.RaceRepository;
import persistence.user.UserRepo;

import server.services.ParticipantService;
import server.services.RaceService;
import server.services.UserService;

import services.AppException;
import services.IObserver;
import services.IServices;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A proxy class that implements the IServices interface and provides
 * thread-safe access to the services.
 * 
 * @throws AppException
 * 
 * @author rzv
 */
public class ServicesContainer implements IServices {
    private final ParticipantService participantService;
    private final RaceService raceService;
    private final UserService userService;

    private final Map<String, IObserver> loggedClients;
    private final int THREADS = 3;

    private static final Logger logger = LogManager.getLogger(ServicesContainer.class);

    public ServicesContainer(ParticipantRepo pRepo, RaceRepository rRepo, UserRepo uRepo) {
        participantService = new ParticipantService(pRepo);
        raceService = new RaceService(rRepo);
        userService = new UserService(uRepo);
        loggedClients = new ConcurrentHashMap<>();
    }

    /**
     * Notifies all logged clients that there is a new update.
     
     */
    private void notifyClients(Object param) {
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        for (String clientUsername : loggedClients.keySet()) {
            IObserver client = loggedClients.get(clientUsername);
            if (client != null) {
                executor.execute(() -> {
                    try {
                        logger.debug("Notifying user " + clientUsername);
                        client.update(param);
                    } catch (AppException e) {
                        logger.error("Error notifying user {} {}", clientUsername, e);
                    }
                });
            }
        }
    }

    public synchronized List<ParticipantDTO> getAllParticipants() {
        return participantService.getAllParticipants();
    }

    public synchronized List<ParticipantDTO> getAllParticipantsById(List<Long> ids) {
        return participantService.getAllParticipantsById(ids);
    }

    public synchronized Participant saveParticipant(String name, Integer age, List<Long> races) {
        Participant p = participantService.saveParticipant(name, age, races);
        notifyClients(p);
        return p;
    }

    public synchronized void updateParticipant(Long id, List<Long> races) {
        participantService.updateParticipant(id, races);
        notifyClients(id);
    }


    public synchronized List<RaceDTO> getAllRaces() {
        return raceService.getAllRaces();
    }

    public synchronized List<RaceDTO> getAllRacesById(List<Long> ids) {
        return raceService.getAllRacesById(ids);
    }

    /**    (non-Javadoc)
     * Adds a new user to the stored map of logged users
     * 
     * @see services.IServices#login(model.User, services.IObserver)
     */
    @Override
    public synchronized void login(User user, IObserver client) throws AppException {
        User u = userService.verifyLogin(user.getUsername(), user.getPassword());
        if (u != null) {
            if(loggedClients.get(user.getUsername()) != null)
                throw new AppException("User already logged in!");
            else
                loggedClients.put(user.getUsername(), client);
        } else
            throw new AppException("Wrong credentials.");
    }

    /**    (non-Javadoc)
     * Removes a user from the stored map of logged users
     * 
     * @see services.IServices#logout(model.User, services.IObserver)
     */
    @Override
    public synchronized void logout(User user, IObserver client) throws AppException {
        if (user != null && user.getUsername() != null && loggedClients.containsKey(user.getUsername())) {
            loggedClients.remove(user.getUsername());
        } else if (client != null && loggedClients.containsValue(client)) {
            loggedClients.values().removeIf(obs -> obs.equals(client));
        } else {
            throw new AppException("User already logged out.");
        }
    }

}
