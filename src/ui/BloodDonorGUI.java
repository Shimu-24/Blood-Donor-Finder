package ui;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Donor;
import service.DonorService;
@SuppressWarnings("serial")
public class BloodDonorGUI extends JFrame {
 private static final Color RED = new Color(165, 30, 45);
 private static final Color BG = new Color(253, 244, 244);
 private static final String[] GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
 private JTextField txtId, txtName, txtPhone, txtArea, txtDate, txtFindArea;
 private JComboBox<String> cmbGroup, cmbFindGroup;
 private JCheckBox chkAvailable;
 private JTable donorTable;
 private DefaultTableModel tableModel;
 private JLabel lblSummary;
 private DonorService service;
 public BloodDonorGUI() {
 service = new DonorService();
 setTitle("Blood Donor Finder");
 setSize(1150, 650);
 setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 setLocationRelativeTo(null);
 JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
 mainPanel.setBackground(BG);
 JLabel heading = new JLabel("BLOOD DONOR FINDER", SwingConstants.CENTER);
 heading.setFont(new Font("Arial", Font.BOLD, 28));
 heading.setOpaque(true);
 heading.setBackground(RED);
 heading.setForeground(Color.WHITE);
 heading.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
 mainPanel.add(heading, BorderLayout.NORTH);
 // ----- Bame form -----
 JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 15));
 formPanel.setBackground(BG);
 formPanel.setBorder(BorderFactory.createTitledBorder("Donor Information"));
 txtId = new JTextField();
 txtName = new JTextField();
 txtPhone = new JTextField();
 cmbGroup = new JComboBox<>(GROUPS);
 txtArea = new JTextField();
 txtDate = new JTextField();
 txtDate.setToolTipText("Example: 2026-09-25. Never donated hole faka rakhun");
 addRow(formPanel, "Donor ID:", txtId);
 addRow(formPanel, "Name:", txtName);
 addRow(formPanel, "Phone:", txtPhone);
 addRow(formPanel, "Blood Group:", cmbGroup);
 addRow(formPanel, "Area:", txtArea);
 addRow(formPanel, "Last Donation (YYYY-MM-DD):", txtDate);
 // ----- Dane find bar + table -----
 JPanel findPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
 findPanel.setBackground(BG);
 cmbFindGroup = new JComboBox<>();
 cmbFindGroup.addItem("All");
 for (String g : GROUPS) {
 cmbFindGroup.addItem(g);
 }
 txtFindArea = new JTextField(9);
 chkAvailable = new JCheckBox("Only Available");
 chkAvailable.setBackground(BG);
 JButton btnFind = makeButton("Find");
 JButton btnAll = makeButton("Show All");
 findPanel.add(new JLabel("Group:"));
 findPanel.add(cmbFindGroup);
 findPanel.add(new JLabel("Area:"));
 findPanel.add(txtFindArea);
 findPanel.add(chkAvailable);
 findPanel.add(btnFind);
 findPanel.add(btnAll);
 tableModel = new DefaultTableModel(
 new String[] {"ID", "Name", "Phone", "Group", "Area", "Last Donation", "Status"}, 0) {
 @Override
 public boolean isCellEditable(int row, int column) {
 return false;
 }
 };
 donorTable = new JTable(tableModel);
 donorTable.setRowHeight(26);
 donorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
 donorTable.getColumnModel().getColumn(0).setPreferredWidth(40);
 donorTable.getColumnModel().getColumn(3).setPreferredWidth(45);
 donorTable.getColumnModel().getColumn(6).setPreferredWidth(140);
 JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
 rightPanel.setBackground(BG);
 rightPanel.setBorder(BorderFactory.createTitledBorder("Donor Records"));
 rightPanel.add(findPanel, BorderLayout.NORTH);
 rightPanel.add(new JScrollPane(donorTable), BorderLayout.CENTER);
 JPanel leftPanel = new JPanel(new BorderLayout());
 leftPanel.setBackground(BG);
 leftPanel.setPreferredSize(new Dimension(390, 0));
 leftPanel.add(formPanel, BorderLayout.NORTH);
 JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
 centerPanel.setBackground(BG);
 centerPanel.add(leftPanel, BorderLayout.WEST);
 centerPanel.add(rightPanel, BorderLayout.CENTER);
 mainPanel.add(centerPanel, BorderLayout.CENTER);
 // ----- Niche button + summary -----
 JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
 buttonPanel.setBackground(BG);
 JButton btnAdd = makeButton("Add Donor");
 JButton btnUpdate = makeButton("Update");
 JButton btnDelete = makeButton("Delete");
 JButton btnSearch = makeButton("Search by ID");
 JButton btnClear = makeButton("Clear");
 buttonPanel.add(btnAdd);
 buttonPanel.add(btnUpdate);
 buttonPanel.add(btnDelete);
 buttonPanel.add(btnSearch);
 buttonPanel.add(btnClear);
 lblSummary = new JLabel("", SwingConstants.CENTER);
 lblSummary.setFont(new Font("Arial", Font.BOLD, 15));
 lblSummary.setForeground(RED);
 JPanel bottomPanel = new JPanel(new BorderLayout(5, 8));
 bottomPanel.setBackground(BG);
 bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
 bottomPanel.add(buttonPanel, BorderLayout.NORTH);
 bottomPanel.add(lblSummary, BorderLayout.SOUTH);
 mainPanel.add(bottomPanel, BorderLayout.SOUTH);
 add(mainPanel);
 btnAdd.addActionListener(e -> addDonor());
 btnUpdate.addActionListener(e -> updateDonor());
 btnDelete.addActionListener(e -> deleteDonor());
 btnSearch.addActionListener(e -> searchDonor());
 btnClear.addActionListener(e -> clearFields());
 btnFind.addActionListener(e -> findDonors());
 btnAll.addActionListener(e -> showAll());
 donorTable.getSelectionModel().addListSelectionListener(e -> {
 if (!e.getValueIsAdjusting()) {
 loadSelectedDonor();
 }
 });
 refreshTable(service.getAllDonors());
 setVisible(true);
 if (service.isLoadFailed()) {
 showMsg("donors.txt porte problem hoyeche. File ta check korun, ekhon save hobe na.");
 }
 }
 private void addRow(JPanel panel, String label, JComponent field) {
 panel.add(new JLabel(label));
 panel.add(field);
 }
 private JButton makeButton(String text) {
 JButton button = new JButton(text);
 button.setBackground(RED);
 button.setForeground(Color.WHITE);
 button.setOpaque(true);
 button.setBorderPainted(false);
 button.setFocusPainted(false);
 button.setFont(new Font("Arial", Font.BOLD, 13));
 button.setMargin(new Insets(8, 12, 8, 12));
 return button;
 }
 private void showMsg(String message) {
 JOptionPane.showMessageDialog(this, message);
 }
 // Form theke Donor banay, vul thakle null
 private Donor readForm() {
 String id = txtId.getText().trim();
 String name = txtName.getText().trim();
 String phone = txtPhone.getText().trim();
 String area = txtArea.getText().trim();
 String dateText = txtDate.getText().trim();
 if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || area.isEmpty()) {
 showMsg("Please fill in ID, name, phone and area.");
 return null;
 }
 if ((id + name + area).contains("|")) {
 showMsg("The | character is not allowed.");
 return null;
 }
 if (!phone.matches("01[0-9]{9}")) {
 showMsg("Phone must be 11 digits and start with 01.");
 return null;
 }
 LocalDate date = null;
 if (!dateText.isEmpty()) {
 try {
 date = LocalDate.parse(dateText);
 } catch (DateTimeParseException ex) {
 showMsg("Date must be like 2026-09-25.");
 return null;
 }
 if (date.isAfter(LocalDate.now())) {
 showMsg("Last donation date cannot be in the future.");
 return null;
 }
 }
 String group = (String) cmbGroup.getSelectedItem();
 return new Donor(id, name, phone, group, area, date);
 }
 private void saveAndRefresh(String message) {
 boolean saved = service.saveToFile();
 refreshTable(service.getAllDonors());
 clearFields();
 showMsg(saved ? message : message + "\nWarning: could not save to file!");
 }
 private void addDonor() {
 Donor donor = readForm();
 if (donor == null) {
 return;
 }
 if (service.addDonor(donor)) {
 saveAndRefresh("Donor added successfully!");
 } else {
 showMsg("Donor ID already exists!");
 }
 }
 private void updateDonor() {
 Donor d = readForm();
 if (d == null) {
 return;
 }
 boolean updated = service.updateDonor(d.getDonorId(), d.getName(), d.getPhone(),
 d.getBloodGroup(), d.getArea(), d.getLastDonation());
 if (updated) {
 saveAndRefresh("Donor updated successfully!");
 } else {
 showMsg("Donor not found!");
 }
 }
 private void deleteDonor() {
 String id = txtId.getText().trim();
 if (service.searchDonor(id) == null) {
 showMsg("Donor not found! Enter a valid ID.");
 return;
 }
 int choice = JOptionPane.showConfirmDialog(this,
 "Are you sure you want to delete this donor?",
 "Delete Confirmation", JOptionPane.YES_NO_OPTION);
 if (choice == JOptionPane.YES_OPTION) {
 service.deleteDonor(id);
 saveAndRefresh("Donor deleted successfully!");
 }
 }
 private void searchDonor() {
 Donor d = service.searchDonor(txtId.getText().trim());
 if (d == null) {
 showMsg("Donor not found!");
 return;
 }
 fillForm(d);
 showMsg(d.getDetails());
 }
 private void findDonors() {
 ArrayList<Donor> result = service.findDonors(
 (String) cmbFindGroup.getSelectedItem(),
 txtFindArea.getText().trim(),
 chkAvailable.isSelected());
 refreshTable(result);
 if (result.isEmpty()) {
 showMsg("No donor found.");
 }
 }
 private void showAll() {
 cmbFindGroup.setSelectedIndex(0);
 txtFindArea.setText("");
 chkAvailable.setSelected(false);
 refreshTable(service.getAllDonors());
 }
 private void fillForm(Donor d) {
 txtId.setText(d.getDonorId());
 txtName.setText(d.getName());
 txtPhone.setText(d.getPhone());
 cmbGroup.setSelectedItem(d.getBloodGroup());
 txtArea.setText(d.getArea());
 txtDate.setText(d.getLastDonation() == null ? "" : d.getLastDonation().toString());
 }
 private void loadSelectedDonor() {
 int row = donorTable.getSelectedRow();
 if (row >= 0) {
 Donor d = service.searchDonor(tableModel.getValueAt(row, 0).toString());
 fillForm(d);
 }
 }
 private void clearFields() {
 txtId.setText("");
 txtName.setText("");
 txtPhone.setText("");
 cmbGroup.setSelectedIndex(0);
 txtArea.setText("");
 txtDate.setText("");
 donorTable.clearSelection();
 }
 private void refreshTable(ArrayList<Donor> list) {
 tableModel.setRowCount(0);
 for (Donor d : list) {
 tableModel.addRow(new Object[] {
 d.getDonorId(), d.getName(), d.getPhone(), d.getBloodGroup(), d.getArea(),
 d.getLastDonation() == null ? "Never" : d.getLastDonation(), d.getStatus()
 });
 }
 lblSummary.setText("Total Donors: " + service.getAllDonors().size()
 + " | Available Now: " + service.countAvailable());
 }
}