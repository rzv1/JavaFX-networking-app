package server;

import model.Participant;
import model.ParticipantDTO;
import model.RaceDTO;
import model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import persistence.repository.ParticipantRepo;
import persistence.repository.RaceRepository;
import persistence.repository.UserRepo;
import services.AppException;
import services.IObserver;
import services.IServices;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServicesImpl implements IServices {
    private final ParticipantService participantService;
    private final RaceService raceService;
    private final UserService userService;
    private final Map<String, IObserver> loggedClients;
    private final int defaultThreadsNo = 3;
    private static final Logger logger = LogManager.getLogger(ServicesImpl.class);
    public ServicesImpl(ParticipantRepo pRepo, RaceRepository rRepo, UserRepo uRepo) {
        participantService = new ParticipantService(pRepo);
        raceService = new RaceService(rRepo);
        userService = new UserService(uRepo);
        loggedClients = new ConcurrentHashMap<>();
    }

    private void notifyClients() {
        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);
        for (String clientUsername : loggedClients.keySet()) {
            IObserver client = loggedClients.get(clientUsername);
            if (client != null) {
                executor.execute(() -> {
                    try {
                        logger.debug("Notifying user " + clientUsername);
                        client.update();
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
        notifyClients();
        return p;
    }

    public synchronized void updateParticipant(Long id, List<Long> races) {
        participantService.updateParticipant(id, races);
        notifyClients();
    }

    public synchronized List<RaceDTO> getAllRaces() {
        return raceService.getAllRaces();
    }

    public synchronized List<RaceDTO> getAllRacesById(List<Long> ids) {
        return raceService.getAllRacesById(ids);
    }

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

    @Override
    public synchronized void logout(User user, IObserver client) throws AppException {
        if (loggedClients.containsKey(user.getUsername())){
            loggedClients.remove(user.getUsername());
        } else {
            throw new AppException("User already logged out.");
        }
    }
}
