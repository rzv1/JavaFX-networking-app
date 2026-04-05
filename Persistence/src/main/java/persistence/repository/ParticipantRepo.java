package persistence.repository;

import model.Participant;
import persistence.IParticipantRepo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ParticipantRepo implements IParticipantRepo {
    private static final Logger logger = LogManager.getLogger(ParticipantRepo.class);
    private final JdbcUtils jdbc;
    public ParticipantRepo(JdbcUtils jdbc){
        this.jdbc = jdbc;
    }

    @Override
    public List<Participant> findAll() {
        logger.info("Find all participants");
        List<Participant> participants = new ArrayList<>();
        try (var stmt = jdbc.getConnection().prepareStatement("select * from participant")){
            var rs =  stmt.executeQuery();
            while(rs.next()){
                participants.add(getParticipant(rs));
            }
        } catch(SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
        return participants;
    }

    public Participant findOne(Long id){
        try(var stmt = jdbc.getConnection().prepareStatement("select * from participant where id = ?")){
            stmt.setLong(1, id);
            var rs = stmt.executeQuery();
            return getParticipant(rs);
        } catch (SQLException e){
            System.err.println(e.getMessage());
        }
        return null;
    }

    private Participant getParticipant(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        Integer age = rs.getInt("age");
        List<Long> races = findAllRacesForParticipant(id);
        Participant p = new Participant(name, age, races);
        p.setID(id);
        return p;
    }

    public Participant save(Participant p){
        logger.info("Save participant");
        try (var stmt = jdbc.getConnection().prepareStatement("insert into participant(name, age) values (?,?)", Statement.RETURN_GENERATED_KEYS)){
            stmt.setString(1, p.getName());
            stmt.setInt(2, p.getAge());
            stmt.executeUpdate();
            var rs = stmt.getGeneratedKeys();
            if(rs.next()){
                Long p_id = rs.getLong(1);
                p.setID(p_id);
                p.getRaces().forEach(id -> saveRegistration(p_id, id));
            }
           return p;
        }catch (SQLException e){
            System.err.println(e.getMessage());
        }
        return null;
    }

    public List<Long> findAllRacesForParticipant(Long id){
        logger.info("Finding all races for participant with id: "+id);
        List<Long> races = new ArrayList<>();
        try(var stmt = jdbc.getConnection().prepareStatement("select race from registration where participant = ?")){
            stmt.setLong(1,id);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                races.add(rs.getLong("race"));
            }
        } catch(SQLException e){
            System.err.println(e.getMessage());
        }
        logger.traceExit();
        return races;
    }

    public void saveRegistration(Long participantId, Long raceId){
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

    public void deleteRegistration(Long participantId, Long raceId){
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
