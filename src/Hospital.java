import java.util.ArrayList;

public class Hospital {
    
    public static void main(String[] args){

    java.util.Scanner scanner = new java.util.Scanner(System.in);
    System.out.print("Waiting room capacity: ");
    int waitingRoomCapacity = scanner.nextInt();
    System.out.print("Number of doctors: ");
    int numberofDoctors = scanner.nextInt();
    System.out.print("Number of patients: ");
    int numberofpatients = scanner.nextInt();
    
    if (waitingRoomCapacity < 1 || numberofDoctors < 1 || numberofpatients < 1) {
        System.out.println("All numbers must be positive integers.");
        return;
    }

   System.out.println("Patients arriving:");
   for(int i=1; i <=numberofpatients;i++){
    System.out.print("P" +i + " ");
   }System.out.println();

   WaitingRoom waitingRoom = new WaitingRoom(waitingRoomCapacity,numberofpatients);
   TreatmentRoomManager treatmentRoomManager = new TreatmentRoomManager();

   ArrayList<Doctor> doctors = new ArrayList<>();
   ArrayList<Patient> patients = new ArrayList<>();


   for(int i=1; i <=numberofDoctors;i++){
    Doctor doctor = new Doctor(i, waitingRoom, treatmentRoomManager);
    doctors.add(doctor);
    doctor.start();
   }
   for(int i=1; i<=numberofpatients;i++){
    Patient patient = new Patient(i ,waitingRoom);
    patients.add(patient);
    patient.start();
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

