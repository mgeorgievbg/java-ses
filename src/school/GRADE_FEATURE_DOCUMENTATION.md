# Student Grade/Score Feature Implementation Guide

## Overview
This implementation adds comprehensive grade and score tracking functionality to the Course Enrollment System. Students can view their grades and scores in their dashboard, and administrators can assign grades through the admin panel.

## Database Schema Changes

### Enrollments Collection
The `enrollments` collection now includes these additional fields:

```javascript
{
  _id: ObjectId,
  userId: ObjectId,
  courseId: ObjectId,
  semester: String,
  enrollmentDate: Date,
  status: String,
  
  // NEW FIELDS FOR GRADES
  score: Number,              // Numeric score (0-100)
  grade: String,              // Letter grade (A, B, C, D, F, Incomplete, Withdraw)
  gradeComments: String,      // Optional comments from instructor
  gradedAt: Date             // Timestamp when grade was assigned
}
```

## Features Added

### 1. Student Dashboard Enhancements

#### New Statistics Display
- **Current GPA**: Displays calculated GPA based on graded courses
- Shows GPA as "N/A" if no courses have been graded yet
- GPA calculated using 4.0 scale (A=4.0, B=3.0, C=2.0, D=1.0, F=0.0)

#### Enhanced Course Table
New columns added to enrolled courses table:
- **Grade**: Displays letter grade (A, B, C, D, F, or "--" if not graded)
- **Score**: Displays numeric score (0-100, or "--" if not graded)

#### GPA Calculation
```java
GPA = (Sum of [Grade Points × Credits]) / (Total Credits of Graded Courses)
```

Example:
- Course 1: A (4.0) × 3 credits = 12.0
- Course 2: B (3.0) × 4 credits = 12.0
- GPA = (12.0 + 12.0) / (3 + 4) = 24.0 / 7 = 3.43

### 2. Admin Panel - Grade Management

#### Grade Assignment Dialog
A new dialog (`GradeManagementDialog.java`) allows administrators to:

1. **Assign Numeric Scores** (0-100)
   - Input validation ensures scores are within valid range
   - Auto-calculates letter grade based on score

2. **Assign Letter Grades**
   - Options: A, B, C, D, F, Incomplete, Withdraw
   - Can be manually overridden even after auto-calculation

3. **Add Comments** (Optional)
   - Instructors can add feedback or notes about the grade

4. **Grade Scale** (Default):
   - A: 90-100
   - B: 80-89
   - C: 70-79
   - D: 60-69
   - F: 0-59

#### Enrollment Management Enhancements
In the "Enrollment Management" tab, add a new button:
- **"Assign Grade"** button to open the grade assignment dialog

## Installation Instructions

### Step 1: Update Database (Optional - supports backward compatibility)
No database migration is required! The system is designed to work with existing enrollments that don't have grades.

However, you can optionally add sample grades to test the feature:

```javascript
// Connect to MongoDB
use jv;

// Add grades to existing enrollments (example)
db.enrollments.updateOne(
  { _id: ObjectId("YOUR_ENROLLMENT_ID") },
  { 
    $set: { 
      score: 85.5,
      grade: "B",
      gradeComments: "Good work!",
      gradedAt: new Date()
    } 
  }
);
```

### Step 2: Copy Updated Files

1. **Replace StudentDashboard.java**
   - Copy the updated `StudentDashboard.java` to your project
   - Location: `src/school/StudentDashboard.java`

2. **Add GradeManagementDialog.java**
   - Copy `GradeManagementDialog.java` to your project
   - Location: `src/school/GradeManagementDialog.java`

3. **Update AdminPanel.java** (Next Section)

### Step 3: Modify AdminPanel.java

Add the grade management button to the Enrollment Management tab. In the `createEnrollmentManagementPanel()` method, add this button:

```java
JButton btnAssignGrade = new JButton("📝 Assign Grade");
btnAssignGrade.setFont(new Font("Arial", Font.BOLD, 14));
btnAssignGrade.setBackground(new Color(155, 89, 182));
btnAssignGrade.setForeground(Color.WHITE);
btnAssignGrade.setFocusPainted(false);
btnAssignGrade.setPreferredSize(new Dimension(150, 35));
btnAssignGrade.addActionListener(e -> assignGrade());
btnPanel.add(btnAssignGrade);
```

And add this method to AdminPanel.java:

```java
private void assignGrade() {
    int row = tblEnrollments.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Please select an enrollment to grade!");
        return;
    }

    try {
        String enrollmentId = (String) enrollmentModel.getValueAt(row, 0);
        String studentName = (String) enrollmentModel.getValueAt(row, 1);
        String courseCode = (String) enrollmentModel.getValueAt(row, 3);

        MongoDatabase database = getDatabase();
        MongoCollection<Document> enrollments = database.getCollection("enrollments");
        
        Document enrollment = enrollments.find(new Document("_id", new ObjectId(enrollmentId))).first();
        
        Double currentScore = null;
        String currentGrade = null;
        
        if (enrollment != null) {
            Object scoreObj = enrollment.get("score");
            if (scoreObj instanceof Integer) {
                currentScore = ((Integer) scoreObj).doubleValue();
            } else if (scoreObj instanceof Double) {
                currentScore = (Double) scoreObj;
            }
            currentGrade = enrollment.getString("grade");
        }

        GradeManagementDialog dialog = new GradeManagementDialog(
            this, enrollmentId, studentName, courseCode, currentScore, currentGrade
        );
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadEnrollments();
            JOptionPane.showMessageDialog(this, "Grade updated successfully!");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
}
```

### Step 4: Update Enrollment Table Columns (in AdminPanel)

Modify the columns in `createEnrollmentManagementPanel()` to include grade information:

```java
String[] columns = {"Enrollment ID", "Student Name", "Username", "Course Code", 
                    "Course Name", "Semester", "Grade", "Score", "Enrollment Date", "Status"};
```

And update the `loadEnrollments()` method to display grades:

```java
// Inside the for loop in loadEnrollments()
Object scoreObj = enrollment.get("score");
String scoreDisplay = "--";
if (scoreObj != null) {
    double score = (scoreObj instanceof Integer) ? 
        ((Integer) scoreObj).doubleValue() : (Double) scoreObj;
    scoreDisplay = String.format("%.1f", score);
}

String grade = enrollment.getString("grade");
String gradeDisplay = (grade != null && !grade.isEmpty()) ? grade : "--";

enrollmentModel.addRow(new Object[] {
    enrollment.getObjectId("_id").toString(),
    studentName,
    username,
    courseCode,
    courseName,
    enrollment.getString("semester"),
    gradeDisplay,      // NEW
    scoreDisplay,      // NEW
    enrollment.getDate("enrollmentDate") != null ?
            enrollment.getDate("enrollmentDate").toString() : "N/A",
    enrollment.getString("status")
});
```

## Testing the Feature

### Test Case 1: Student Views Grades
1. Login as a student who has enrollments
2. View the dashboard
3. Check that:
   - GPA shows "N/A" if no grades assigned
   - Grade and Score columns show "--" for ungraded courses
   - Enrolled courses table displays correctly

### Test Case 2: Admin Assigns Grade
1. Login as admin
2. Go to "Enrollment Management" tab
3. Select an enrollment
4. Click "Assign Grade"
5. Enter score (e.g., 85)
6. Verify letter grade auto-calculates (B)
7. Add optional comments
8. Click "Save Grade"
9. Verify enrollment table updates

### Test Case 3: Student Views Assigned Grade
1. Login as the student from Test Case 2
2. View dashboard
3. Verify:
   - Grade column shows "B"
   - Score column shows "85.0"
   - GPA is calculated and displayed

### Test Case 4: Admin Clears Grade
1. Login as admin
2. Select graded enrollment
3. Click "Assign Grade"
4. Click "Clear"
5. Verify grade is removed

### Test Case 5: Multiple Courses GPA Calculation
1. Assign grades to multiple courses for one student
2. Login as that student
3. Verify GPA is correctly calculated

## Grade Scale Reference

| Letter Grade | Score Range | Grade Points |
|--------------|-------------|--------------|
| A            | 90-100      | 4.0          |
| B            | 80-89       | 3.0          |
| C            | 70-79       | 2.0          |
| D            | 60-69       | 1.0          |
| F            | 0-59        | 0.0          |
| Incomplete   | N/A         | Not counted  |
| Withdraw     | N/A         | Not counted  |

## UI Screenshots Description

### Student Dashboard
```
+------------------------------------------------------------------+
|                     Welcome, [Student Name]                      |
+------------------------------------------------------------------+
| Enrolled Courses: 4  | Total Credits: 12 | GPA: 3.25 | Spring 25|
+------------------------------------------------------------------+
|            My Enrolled Courses                [Browse Courses]   |
+------------------------------------------------------------------+
| Code  | Course    | Instructor | Credits | Schedule | Grade | Score | Status | Action |
|-------|-----------|------------|---------|----------|-------|-------|--------|--------|
| CS101 | Intro CS  | Dr. Smith  |    3    | MWF 9:00 |   A   | 92.5  | active | Drop   |
| MATH  | Calculus  | Dr. Jones  |    4    | TTh 2:00 |   B   | 85.0  | active | Drop   |
| ENG   | Writing   | Prof. Lee  |    3    | MWF 1:00 |   --  |  --   | active | Drop   |
+------------------------------------------------------------------+
```

### Admin Grade Assignment Dialog
```
+------------------------------------------+
|   Assign Grade - John Doe (CS101)       |
+------------------------------------------+
| Student:          John Doe               |
| Course:           CS101                  |
| Score (0-100):    [85.5]                |
| Letter Grade:     [B ▼]                 |
| Comments:         [Good work!...]        |
|                   [                 ]    |
+------------------------------------------+
| [Save Grade] [Clear] [Cancel]           |
+------------------------------------------+
```

## Future Enhancements

1. **Grade History**: Track grade changes over time
2. **Grading Rubrics**: Define custom grading criteria
3. **Grade Distribution**: Show class average and distribution
4. **Weighted Grades**: Support for assignments, midterms, finals
5. **Grade Export**: Export transcripts as PDF
6. **Email Notifications**: Notify students when grades are posted
7. **Grade Appeals**: Allow students to request grade reviews

## Troubleshooting

### Issue: GPA shows "N/A"
**Solution**: This is normal if no courses have been graded yet. Assign at least one grade to see GPA calculation.

### Issue: Grade button doesn't appear in AdminPanel
**Solution**: Ensure you've added the button to the enrollment management panel's button panel.

### Issue: Score doesn't auto-calculate grade
**Solution**: Check that the KeyListener is properly attached to txtScore field in GradeManagementDialog.

### Issue: Database connection error
**Solution**: Verify MongoDB is running on localhost:27017 and the "jv" database exists.

## Code Architecture

### Class Diagram
```
StudentDashboard
├── loadDashboardData()
│   ├── Calculate GPA
│   ├── Load enrollments with grades
│   └── Display statistics
├── calculateLetterGrade()
└── getGradePoint()

AdminPanel
├── createEnrollmentManagementPanel()
├── assignGrade() [NEW]
└── loadEnrollments() [UPDATED]

GradeManagementDialog [NEW]
├── autoCalculateGrade()
├── saveGrade()
├── clearGrade()
└── calculateLetterGrade()
```

## Support

For issues or questions:
1. Check MongoDB connection
2. Verify all files are in correct package (school)
3. Ensure MongoDB driver dependency is in pom.xml
4. Check console for error messages

## License
This enhancement is part of the Course Enrollment System project.
