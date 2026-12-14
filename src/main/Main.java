package main;
import javax.swing.SwingUtilities;
import ui.BloodDonorGUI;
public class Main {
 public static void main(String[] args) {
 SwingUtilities.invokeLater(() -> {
 new BloodDonorGUI();
 });
 }
}