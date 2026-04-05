package persistence.repository;

import model.Race;
import persistence.IRaceRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RaceRepository implements IRaceRepository {
    private static final Logger logger = LogManager.getLogger(RaceRepository.class);
    private final JdbcUtils jdbc;
    public RaceRepository(JdbcUtils jdbc) {
        this.jdbc = jdbc;
    }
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

    private Race getRace(ResultSet rs) throws SQLException {
        Long id = rs.getLong(1);
        String style = rs.getString("style");
        String distance = rs.getString("distance");
        List<Long> participants = findAllParticipantsForRace(id);
        Race r = new Race(distance, style, participants);
        r.setID(id);
        return r;
    }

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
