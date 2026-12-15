import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    private static final String SELECT_BASE =
            "SELECT m.member_id, m.name, m.phone, m.email, m.gender, "
          + "m.join_date, m.expiry_date, m.plan_id, p.plan_name "
          + "FROM members m INNER JOIN plans p ON m.plan_id = p.plan_id ";

    public void addMember(Member m) throws SQLException {
        String sql = "INSERT INTO members "
                   + "(name, phone, email, gender, join_date, expiry_date, plan_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            LocalDate expiry = m.getJoinDate().plusMonths(getDurationMonths(con, m.getPlanId()));
            m.setExpiryDate(expiry);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getName());
                ps.setString(2, m.getPhone());
                ps.setString(3, m.getEmail());
                ps.setString(4, m.getGender());
                ps.setString(5, m.getJoinDate().toString());
                ps.setString(6, expiry.toString());
                ps.setInt(7, m.getPlanId());
                ps.executeUpdate();
            }
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY m.member_id";
        List<Member> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        String sql = SELECT_BASE
                   + "WHERE m.name LIKE ? OR m.phone LIKE ? OR CAST(m.member_id AS TEXT) = ? "
                   + "ORDER BY m.member_id";
        List<Member> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void updateMember(Member m) throws SQLException {
        String sql = "UPDATE members SET name = ?, phone = ?, email = ?, gender = ?, "
                   + "join_date = ?, expiry_date = ?, plan_id = ? WHERE member_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            LocalDate expiry = m.getJoinDate().plusMonths(getDurationMonths(con, m.getPlanId()));
            m.setExpiryDate(expiry);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getName());
                ps.setString(2, m.getPhone());
                ps.setString(3, m.getEmail());
                ps.setString(4, m.getGender());
                ps.setString(5, m.getJoinDate().toString());
                ps.setString(6, expiry.toString());
                ps.setInt(7, m.getPlanId());
                ps.setInt(8, m.getId());
                ps.executeUpdate();
            }
        }
    }

    // DELETE (payments of this member are removed first, because of the foreign key)
    public void deleteMember(int memberId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM payments WHERE member_id = ?")) {
                ps.setInt(1, memberId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM members WHERE member_id = ?")) {
                ps.setInt(1, memberId);
                ps.executeUpdate();
            }
        }
    }

    private int getDurationMonths(Connection con, int planId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT duration_months FROM plans WHERE plan_id = ?")) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("duration_months");
                }
                throw new SQLException("Plan not found: " + planId);
            }
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("member_id"));
        m.setName(rs.getString("name"));
        m.setPhone(rs.getString("phone"));
        m.setEmail(rs.getString("email"));
        m.setGender(rs.getString("gender"));
        m.setJoinDate(LocalDate.parse(rs.getString("join_date")));
        m.setExpiryDate(LocalDate.parse(rs.getString("expiry_date")));
        m.setPlanId(rs.getInt("plan_id"));
        m.setPlanName(rs.getString("plan_name"));
        return m;
    }
}