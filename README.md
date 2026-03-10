# Clinic Management System

## Project Overview
A comprehensive Android application for managing clinic operations including patient records, appointments, and consultations. Built with clean architecture and modern Android development practices.

## Student Information
- **Project ID**: 26937
- **Project Type**: Midterm Clinic Management Application

## Screenshots

<table>
  <tr>
    <td><img src="images/home%20page%20.png" width="400" alt="Home Page"/><br/><b>Home Page</b></td>
    <td><img src="images/adding%20a%20patient.png" width="400" alt="Adding a Patient"/><br/><b>Adding a Patient</b></td>
  </tr>
  <tr>
    <td><img src="images/adding%20an%20appointment.png" width="400" alt="Adding an Appointment"/><br/><b>Adding an Appointment</b></td>
    <td><img src="images/adding%20a%20consultation.png" width="400" alt="Adding a Consultation"/><br/><b>Adding a Consultation</b></td>
  </tr>
  <tr>
    <td colspan="2" align="center"><img src="images/patient%20list.png" width="400" alt="Patient List"/><br/><b>Patient List</b></td>
  </tr>
</table>

## Features Implemented

### 1. Multi-Screen Navigation
The application consists of 5 main activities with explicit intent navigation:
- **MainActivity**: Dashboard/Home screen with clinic branding
- **PatientActivity**: Add new patients
- **AppointmentActivity**: Schedule appointments
- **ConsultationActivity**: Record consultation details
- **PatientListActivity**: View all patients and export to CSV

All activities include back navigation arrows in the toolbar for easy navigation.

### 2. Model Classes
Three relational model classes with proper encapsulation:

#### Patient Model
- `id` (Integer): Primary key
- `fullName` (String): Patient's full name
- `phone` (String): Contact number
- `gender` (String): Gender selection
- `birthDate` (String): Date of birth

#### Appointment Model
- `id` (Integer): Primary key
- `patientId` (Integer): Foreign key to Patient
- `date` (String): Appointment date
- `reason` (String): Reason for visit

#### Consultation Model
- `id` (Integer): Primary key
- `appointmentId` (Integer): Foreign key to Appointment
- `diagnosis` (String): Medical diagnosis
- `prescription` (String): Prescribed medication
- `fee` (Double): Consultation fee
- `followUpRequired` (Boolean): Follow-up checkbox

### 3. UI Design Components

#### Input Components
- **EditText**: Used for text inputs (name, phone, diagnosis, prescription)
- **Spinner**: Gender selection and patient/appointment selection
- **CheckBox**: Follow-up required indicator
- **ImageView**: Clinic logo on dashboard
- **ListView**: Custom adapter for displaying patient list
- **DatePicker**: Date selection for birth dates and appointments

#### Validation Rules
- No empty fields allowed
- Fee must be numeric with minimum 5 digits (at least 10000)
- Dates selected through DatePicker
- Birth dates cannot be in the future
- Appointment dates cannot be in the past

### 4. SQLite Database (CRUD Operations)

#### Database Structure
Three relational tables with foreign key constraints:

**patients table**
```sql
CREATE TABLE patients (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    phone TEXT NOT NULL,
    gender TEXT NOT NULL,
    birth_date TEXT NOT NULL
)
```

**appointments table**
```sql
CREATE TABLE appointments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id INTEGER NOT NULL,
    date TEXT NOT NULL,
    reason TEXT NOT NULL,
    FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE
)
```

**consultations table**
```sql
CREATE TABLE consultations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    appointment_id INTEGER NOT NULL,
    diagnosis TEXT NOT NULL,
    prescription TEXT NOT NULL,
    fee REAL NOT NULL,
    follow_up_required INTEGER NOT NULL,
    FOREIGN KEY(appointment_id) REFERENCES consultations(id) ON DELETE CASCADE
)
```

#### CRUD Operations
All tables support:
- **Create**: Add new records with validation
- **Read**: Retrieve single or all records
- **Update**: Modify existing records
- **Delete**: Remove records with cascade deletion

#### Exception Handling
- Try-catch blocks for all database operations
- SQLiteException handling for constraint violations
- Proper resource management (cursor and database closing)
- Error logging for debugging

### 5. SharedPreferences
Persistent storage for:
- **Clinic Name**: Displayed on dashboard (default: "HealthCare Clinic")
- **Default Consultation Fee**: Pre-filled in consultation form (default: "50000")

### 6. CSV Export
- Export patient list to CSV file
- File saved to: `/Documents/ClinicExports/patients_[timestamp].csv`
- CSV format includes: ID, Full Name, Phone, Gender, Birth Date
- File path displayed in TextView after successful export
- Toast notification confirms export success
- Permission handling for storage access

### 7. Broadcast Receiver
- **NetworkReceiver**: Monitors internet connectivity status
- Registered in MainActivity
- Shows toast notifications when connection status changes
- Properly unregistered in onDestroy() to prevent memory leaks

### 8. Additional Features

#### Back Navigation
- All activities include toolbar with back arrow
- Clicking back arrow returns to previous screen
- Proper activity hierarchy defined in AndroidManifest

#### Custom ListView Adapter
- PatientAdapter for displaying patient information
- Custom layout (item_patient.xml) with formatted data
- Shows: Name, Phone, Gender, Birth Date

#### Professional UI Design
- Color-coded activities for easy identification
- Material Design principles
- Rounded corners on input fields
- Consistent spacing and padding
- Clean, modern interface

## Project Structure

```
com.example.a26937_midterm_clinic/
├── activities/
│   ├── MainActivity.java
│   ├── PatientActivity.java
│   ├── AppointmentActivity.java
│   ├── ConsultationActivity.java
│   └── PatientListActivity.java
├── model/
│   ├── Patient.java
│   ├── Appointment.java
│   └── Consultation.java
├── dao/
│   └── DatabaseHelper.java
└── utils/
    ├── CSVExporter.java
    ├── NetworkReceiver.java
    └── PatientAdapter.java
```

## Permissions Required
- `ACCESS_NETWORK_STATE`: Monitor internet connectivity
- `WRITE_EXTERNAL_STORAGE`: Export CSV files (API < 33)
- `READ_EXTERNAL_STORAGE`: Read exported files (API < 33)

## Technical Specifications
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Language**: Java
- **Database**: SQLite with foreign key constraints
- **Architecture**: Clean separation of concerns

## How to Use

### Adding a Patient
1. Click "Add Patient" on dashboard
2. Fill in all required fields
3. Select gender from spinner
4. Pick birth date (cannot be future date)
5. Click "Save Patient"

### Creating an Appointment
1. Click "Add Appointment" on dashboard
2. Select patient from dropdown
3. Choose appointment date (cannot be past date)
4. Enter reason for visit
5. Click "Save Appointment"

### Recording a Consultation
1. Click "Add Consultation" on dashboard
2. Select appointment from dropdown
3. Enter diagnosis and prescription
4. Enter consultation fee (minimum 10000)
5. Check follow-up box if needed
6. Click "Save Consultation"

### Viewing and Exporting Patients
1. Click "View Patients" on dashboard
2. Browse patient list
3. Click "Export to CSV" to save data
4. File location displayed below button

## Database Relationships
- One Patient can have multiple Appointments (1:N)
- One Appointment can have one Consultation (1:1)
- Cascade deletion: Deleting a patient removes all related appointments and consultations

## Error Handling
- Input validation with user-friendly error messages
- Database exception handling with logging
- Permission request handling for file operations
- Null checks for database queries

## Future Enhancements
- Edit and delete functionality for all entities
- Search and filter capabilities
- Appointment reminders
- Report generation
- User authentication
- Cloud backup

## Testing Recommendations
1. Test all CRUD operations for each entity
2. Verify foreign key constraints
3. Test date validations (past/future restrictions)
4. Verify CSV export with different data sets
5. Test network receiver with airplane mode
6. Verify SharedPreferences persistence
7. Test back navigation from all screens

## Conclusion

This clinic management application demonstrates comprehensive Android development skills including database management, UI design, data validation, file operations, and system integration. The clean architecture ensures maintainability and scalability for future enhancements.
