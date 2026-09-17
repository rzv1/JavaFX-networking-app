package persistence.race;

import model.Race;
import persistence.utils.JdbcUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link IRaceRepository}.
 * 
 * @throws SQLException if any error occurs during the SQL execution.
 * 
 * @author rzv
 */
public class RaceRepository implements IRaceRepository {
    private static final Logger logger = LogManager.getLogger(RaceRepository.class);
    private final JdbcUtils jdbc;
    public RaceRepository(JdbcUtils jdbc) {
        this.jdbc = jdbc;
    }
    
    /**    (non-Javadoc)
     * Executes `select * from race` and returns the list of races.
     * @return the list of races if found, null otherwise
     * 
     * @see persistence.base.IRepo#findAll()
     */
    @Override
    public List<Race> findAll() {
        logger.info("Find all races");
        List<Race> races = new ArrayList<>();
        try(var stmt = jdbc.getConnection().prepareStatement("select * from race")){
            var rs = stmt.executeQuery();
            while(rs.next()){
                races.add(getRace(rs));
            }
        }catch(SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
        return races;
    }

    /**
     * Creates a race from a result set.
     
     * @param rs result set
     * @return the race
     */
    private Race getRace(ResultSet rs) throws SQLException {
        Long id = rs.getLong(1);
        String style = rs.getString("style");
        String distance = rs.getString("distance");
        List<Long> participants = findAllParticipantsForRace(id);
        Race r = new Race(distance, style, participants);
        r.setID(id);
        return r;
    }

    /**    (non-Javadoc)
     * Executes `select * from race where id = ?` and returns the race.
     * 
     * @param id id of the race to find
     * @return the race if found, null otherwise
     * 
     * @see persistence.base.IRepo#findOne(java.lang.Object)
     */
    public Race findOne(Long id) {
        try(var stmt = jdbc.getConnection().prepareStatement("select * from race where id = ?")){
            stmt.setLong(1, id);
            var rs = stmt.executeQuery();
            if(rs.next()){
                return getRace(rs);
            }
        } catch (SQLException e){
            System.err.println(e.getMessage());
        }
        return null;
    }

    /**    (non-Javadoc)
     * Executes `select participant from registration where race = ?` and returns the list of participants for the given race id.
     * 
     * @param id id of the race to find
     * @return the list of participants if found, null otherwise
     * 
     * @see persistence.race.IRaceRepository#findAllParticipantsForRace(java.lang.Long)
     */
    public List<Long> findAllParticipantsForRace(Long id){
        logger.info("Finding all races for participant with id: "+id);
        List<Long> participants = new ArrayList<>();
        try(var stmt = jdbc.getConnection().prepareStatement("select participant from registration where race = ?")){
            stmt.setLong(1,id);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                participants.add(rs.getLong("participant"));
            }
        }catch(SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
        return participants;
    }

    /**    (non-Javadoc)
     * Executes `insert into registration(race, participant) values(?,?)` and saves the registration.
     * 
     * @param raceId id of the race
     * @param participantId id of the participant
     * 
     * @see persistence.race.IRaceRepository#saveRegistration(java.lang.Long, java.lang.Long)
     */
    public void saveRegistration(Long raceId, Long participantId){
        logger.info("Saving registration with id: "+raceId+" and participant: "+participantId);
        try(var stmt = jdbc.getConnection().prepareStatement("insert into registration(race, participant) values(?,?)")){
            stmt.setLong(1,raceId);
            stmt.setLong(2,participantId);
            stmt.executeUpdate();
        }catch (SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
    }

    /**    (non-Javadoc)
     * Executes `delete from registration where race = ? and participant = ?` and deletes the registration.
     * 
     * @param raceId id of the race
     * @param participantId id of the participant
     * 
     * @see persistence.race.IRaceRepository#deleteRegistration(java.lang.Long, java.lang.Long)
     */
    public void deleteRegistration(Long raceId, Long participantId){
        logger.info("Deleting registration with id: "+raceId+" and participant: "+participantId);
        try(var stmt = jdbc.getConnection().prepareStatement("delete from registration where race = ? and participant = ?")){
            stmt.setLong(1,raceId);
            stmt.setLong(2,participantId);
            stmt.executeUpdate();
        }catch (SQLException e){
            System.err.println(e.getMessage());
        }
    }
}
