import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MemberForm extends JFrame {

    private final MemberDAO memberDAO = new MemberDAO();
    private final PlanDAO planDAO = new PlanDAO();

    private JTextField txtName, txtPhone, txtEmail, txtJoinDate, txtSearch;
    private JComboBox<String> cmbGender;
    private JComboBox<Plan> cmbPlan;
    private JTable table;
    private DefaultTableModel tableModel;

    private int selectedId = -1;   

    public MemberForm() {
        super("Gym Membership Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildLeftPanel(), BorderLayout.WEST);
        add(buildRightPanel(), BorderLayout.CENTER);

        loadPlans();
        refreshTable();

        setSize(1050, 540);
        setLocationRelativeTo(null);  
    }


    private JPanel buildLeftPanel() {
        txtName = new JTextField(18);
        txtPhone = new JTextField(18);
        txtEmail = new JTextField(18);
        txtJoinDate = new JTextField(LocalDate.now().toString(), 18);
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbPlan = new JComboBox<>();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Member Details"));
        addRow(form, 0, "Name:", txtName);
        addRow(form, 1, "Phone (10 digits):", txtPhone);
        addRow(form, 2, "Email:", txtEmail);
        addRow(form, 3, "Gender:", cmbGender);
        addRow(form, 4, "Plan:", cmbPlan);
        addRow(form, 5, "Join Date (yyyy-mm-dd):", txtJoinDate);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> addMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnClear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel buttonWrap = new JPanel(new BorderLayout());
        buttonWrap.add(buttons, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.add(form, BorderLayout.NORTH);
        left.add(buttonWrap, BorderLayout.CENTER);
        return left;
    }

    private void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JPanel buildRightPanel() {
        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        btnSearch.addActionListener(e -> searchMembers());
        txtSearch.addActionListener(e -> searchMembers());   // Enter key
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable();
        });

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search (name / phone / ID):"));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnShowAll);

        String[] columns = {"ID", "Name", "Phone", "Email", "Gender", "Plan", "Join Date", "Expiry Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row != -1) fillFormFromRow(row);
        });

        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        return right;
    }


    private void loadPlans() {
        try {
            for (Plan p : planDAO.getAllPlans()) {
                cmbPlan.addItem(p);
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void refreshTable() {
        try {
            fillTable(memberDAO.getAllMembers());
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void fillTable(List<Member> members) {
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getPhone(), m.getEmail(), m.getGender(),
                m.getPlanName(), m.getJoinDate(), m.getExpiryDate()
            });
        }
    }

    private void fillFormFromRow(int row) {
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtPhone.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtEmail.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        cmbGender.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
        txtJoinDate.setText(String.valueOf(tableModel.getValueAt(row, 6)));

        String planName = String.valueOf(tableModel.getValueAt(row, 5));
        for (int i = 0; i < cmbPlan.getItemCount(); i++) {
            if (cmbPlan.getItemAt(i).getName().equals(planName)) {
                cmbPlan.setSelectedIndex(i);
                break;
            }
        }
    }


    private void addMember() {
        Member m = readAndValidateForm();
        if (m == null) return;
        try {
            memberDAO.addMember(m);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this,
                    "Member added.\nMembership expires on " + m.getExpiryDate());
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void updateMember() {
        if (selectedId == -1) {
            showError("Select a member from the table first.");
            return;
        }
        Member m = readAndValidateForm();
        if (m == null) return;
        m.setId(selectedId);
        try {
            memberDAO.updateMember(m);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Member updated.");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteMember() {
        if (selectedId == -1) {
            showError("Select a member from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this member and their payment records?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            memberDAO.deleteMember(selectedId);
            refreshTable();
            clearForm();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void searchMembers() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            refreshTable();
            return;
        }
        try {
            List<Member> result = memberDAO.searchMembers(keyword);
            fillTable(result);
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No members found.");
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtJoinDate.setText(LocalDate.now().toString());
        cmbGender.setSelectedIndex(0);
        if (cmbPlan.getItemCount() > 0) cmbPlan.setSelectedIndex(0);
        table.clearSelection();
        txtName.requestFocus();
    }


    private Member readAndValidateForm() {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();

        if (name.isEmpty()) {
            showError("Name cannot be empty.");
            txtName.requestFocus();
            return null;
        }
        if (!phone.matches("\\d{10}")) {
            showError("Phone must be exactly 10 digits.");
            txtPhone.requestFocus();
            return null;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            showError("Enter a valid email address (or leave it empty).");
            txtEmail.requestFocus();
            return null;
        }

        LocalDate joinDate;
        try {
            joinDate = LocalDate.parse(txtJoinDate.getText().trim());
        } catch (DateTimeParseException ex) {
            showError("Join date must be in yyyy-mm-dd format, for example 2026-12-01.");
            txtJoinDate.requestFocus();
            return null;
        }

        Plan plan = (Plan) cmbPlan.getSelectedItem();
        if (plan == null) {
            showError("No membership plan available.");
            return null;
        }

        String gender = (String) cmbGender.getSelectedItem();
        return new Member(name, phone, email, gender, joinDate, plan.getId());
    }


    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showDbError(SQLException ex) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage();
        if (msg.contains("UNIQUE") && msg.contains("phone")) {
            showError("A member with this phone number already exists.");
        } else {
            showError("Database error: " + msg);
        }
    }
}
