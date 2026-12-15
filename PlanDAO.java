import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanDAO {

    public List<Plan> getAllPlans() throws SQLException {
        String sql = "SELECT plan_id, plan_name, duration_months, fee "
                   + "FROM plans ORDER BY duration_months";
        List<Plan> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Plan(rs.getInt("plan_id"), rs.getString("plan_name"),
                                  rs.getInt("duration_months"), rs.getDouble("fee")));
            }
        }
        return list;
    }
}
