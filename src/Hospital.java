import java.util.ArrayList;

public class Hospital {
    
    public static void main(String[] args){

    java.util.Scanner scanner = new java.util.Scanner(System.in);
    System.out.print("Waiting room capacity: ");
    int waitingRoomCapacity = scanner.nextInt();
    System.out.print("Number of doctors: ");
    int numberOfDoctors = scanner.nextInt();
    System.out.print("Number of patients: ");
    int numberOfPatients = scanner.nextInt();
    scanner.close();
    
    if (waitingRoomCapacity < 1 || numberOfDoctors < 1 || numberOfPatients < 1) {
        System.out.println("All numbers must be positive integers.");
        return;
    }

   System.out.println("Patients arriving:");
   for(int i=1; i <=numberOfPatients;i++){
    System.out.print("P" +i + " ");
   }System.out.println();

   WaitingRoom waitingRoom = new WaitingRoom(waitingRoomCapacity,numberOfPatients);
   TreatmentRoomManager treatmentRoomManager = new TreatmentRoomManager();

   ArrayList<Doctor> doctors = new ArrayList<>();
   ArrayList<Patient> patients = new ArrayList<>();


   for(int i=1; i <=numberOfDoctors;i++){
    Doctor doctor = new Doctor(i, waitingRoom, treatmentRoomManager);
    doctors.add(doctor);
    doctor.start();
   }
   for(int i=1; i<=numberOfPatients;i++){
    Patient patient = new Patient(i ,waitingRoom);
    patients.add(patient);
    patient.start();
    try{
        Thread.sleep(800);
    }catch(InterruptedException e){
        Thread.currentThread().interrupt();
    }
   }
    
   try{
    for(Doctor doctor :doctors){
        doctor.join();
    }
    for(Patient patient :patients){
        patient.join();
    }
    System.out.println("All patients have been treated.");
    System.out.println("Simulation completed.");
   }
   catch(InterruptedException e){
    System.out.println("Thread interrupted");
   }

}


}
