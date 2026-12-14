package model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class Donor extends Person {
 public static final int WAITING_DAYS = 90;
 private String donorId;
 private String bloodGroup;
 private String area;
 private LocalDate lastDonation; 
 public Donor(String donorId, String name, String phone,
 String bloodGroup, String area, LocalDate lastDonation) {
 super(name, phone);
 this.donorId = donorId;
 this.bloodGroup = bloodGroup;
 this.area = area;
 this.lastDonation = lastDonation;
 }
 public String getDonorId() {
 return donorId;
 }
 public String getBloodGroup() {
 return bloodGroup;
 }
 public String getArea() {
 return area;
 }
 public LocalDate getLastDonation() {
 return lastDonation;
 }
 public void setBloodGroup(String bloodGroup) {
 this.bloodGroup = bloodGroup;
 }
 public void setArea(String area) {
 this.area = area;
 }
 public void setLastDonation(LocalDate lastDonation) {
 this.lastDonation = lastDonation;
 }
 public boolean isAvailable() {
 if (lastDonation == null) {
 return true;
 }
 return ChronoUnit.DAYS.between(lastDonation, LocalDate.now()) >= WAITING_DAYS;
 }
 public String getStatus() {
 if (isAvailable()) {
 return "Available";
 }
 return "Wait till " + lastDonation.plusDays(WAITING_DAYS);
 }
 @Override
 public String getDetails() {
 return "Donor ID: " + donorId
 + "\nName: " + getName()
 + "\nPhone: " + getPhone()
 + "\nBlood Group: " + bloodGroup
 + "\nArea: " + area
 + "\nLast Donation: " + (lastDonation == null ? "Never" : lastDonation)
 + "\nStatus: " + getStatus();
 }
}