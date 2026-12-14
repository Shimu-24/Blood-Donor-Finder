package service;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Donor;
public class DonorService {
 private ArrayList<Donor> donors = new ArrayList<>();
 private final Path file = Paths.get("donors.txt");
 private boolean loadFailed = false;
 public DonorService() {
 loadFromFile();
 }
 public boolean isLoadFailed() {
 return loadFailed;
 }
 public ArrayList<Donor> getAllDonors() {
 return donors;
 }
 public Donor searchDonor(String id) {
 for (Donor d : donors) {
 if (d.getDonorId().equalsIgnoreCase(id)) {
 return d;
 }
 }
 return null;
 }
 public boolean addDonor(Donor donor) {
 if (searchDonor(donor.getDonorId()) != null) {
 return false;
 }
 donors.add(donor);
 return true;
 }
 public boolean updateDonor(String id, String name, String phone,
 String bloodGroup, String area, LocalDate lastDonation) {
 Donor d = searchDonor(id);
 if (d == null) {
 return false;
 }
 d.setName(name);
 d.setPhone(phone);
 d.setBloodGroup(bloodGroup);
 d.setArea(area);
 d.setLastDonation(lastDonation);
 return true;
 }
 public boolean deleteDonor(String id) {
 Donor d = searchDonor(id);
 if (d == null) {
 return false;
 }
 donors.remove(d);
 return true;
 }
 public ArrayList<Donor> findDonors(String bloodGroup, String area, boolean onlyAvailable) {
 ArrayList<Donor> result = new ArrayList<>();
 for (Donor d : donors) {
 boolean groupOk = bloodGroup.equals("All") || d.getBloodGroup().equals(bloodGroup);
 boolean areaOk = d.getArea().toLowerCase().contains(area.toLowerCase());
 boolean availableOk = !onlyAvailable || d.isAvailable();
 if (groupOk && areaOk && availableOk) {
 result.add(d);
 }
 }
 return result;
 }
 public int countAvailable() {
 int count = 0;
 for (Donor d : donors) {
 if (d.isAvailable()) {
 count++;
 }
 }
 return count;
 }
 public boolean saveToFile() {
 if (loadFailed) {
 return false; 
 }
 List<String> lines = new ArrayList<>();
 for (Donor d : donors) {
 String date = d.getLastDonation() == null ? "" : d.getLastDonation().toString();
 lines.add(String.join("|", d.getDonorId(), d.getName(), d.getPhone(),
 d.getBloodGroup(), d.getArea(), date));
 }
 try {
 Files.write(file, lines, StandardCharsets.UTF_8);
 return true;
 } catch (IOException ex) {
 return false;
 }
 }
 private void loadFromFile() {
 if (!Files.exists(file)) {
 return; 
 }
 try {
 for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
 if (line.isBlank()) {
 continue;
 }
 String[] p = line.split("\\|", -1);
 LocalDate date = p[5].isEmpty() ? null : LocalDate.parse(p[5]);
 donors.add(new Donor(p[0], p[1], p[2], p[3], p[4], date));
 }
 } catch (IOException | RuntimeException ex) {
 loadFailed = true;
 }
 }
}
