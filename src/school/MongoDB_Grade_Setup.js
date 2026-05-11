// ==================== MongoDB Setup Script for Grade Feature Testing ====================
// Run this in MongoDB Shell or MongoDB Compass to set up test data

// Use the jv database
use jv;

// Sample: Add grades to existing enrollments for testing
// Replace the ObjectIds with actual IDs from your database

// Example 1: Add an A grade (score 92.5)
db.enrollments.updateOne(
  { 
    // Replace with actual enrollment ID
    _id: ObjectId("YOUR_ENROLLMENT_ID_HERE") 
  },
  { 
    $set: { 
      score: 92.5,
      grade: "A",
      gradeComments: "Excellent work! Great participation and understanding of concepts.",
      gradedAt: new Date()
    } 
  }
);

// Example 2: Add a B grade (score 85.0)
db.enrollments.updateOne(
  { 
    _id: ObjectId("YOUR_ENROLLMENT_ID_HERE") 
  },
  { 
    $set: { 
      score: 85.0,
      grade: "B",
      gradeComments: "Good performance overall. Keep up the good work!",
      gradedAt: new Date()
    } 
  }
);

// Example 3: Add a C grade (score 75.0)
db.enrollments.updateOne(
  { 
    _id: ObjectId("YOUR_ENROLLMENT_ID_HERE") 
  },
  { 
    $set: { 
      score: 75.0,
      grade: "C",
      gradeComments: "Satisfactory work. Consider attending office hours for additional help.",
      gradedAt: new Date()
    } 
  }
);

// Query to find all enrollments for a specific student (for testing)
// Replace with actual student user ID
db.enrollments.find({ 
  userId: ObjectId("YOUR_STUDENT_ID_HERE") 
}).pretty();

// Query to find all graded enrollments
db.enrollments.find({ 
  grade: { $exists: true, $ne: null } 
}).pretty();

// Query to find all ungraded enrollments
db.enrollments.find({ 
  $or: [
    { grade: { $exists: false } },
    { grade: null },
    { grade: "" }
  ]
}).pretty();

// Calculate average score across all enrollments
db.enrollments.aggregate([
  { $match: { score: { $exists: true, $ne: null } } },
  { $group: { 
      _id: null, 
      averageScore: { $avg: "$score" },
      count: { $sum: 1 }
  }}
]);

// Remove grades from specific enrollment (for testing clear functionality)
db.enrollments.updateOne(
  { _id: ObjectId("YOUR_ENROLLMENT_ID_HERE") },
  { 
    $unset: { 
      score: "",
      grade: "",
      gradeComments: "",
      gradedAt: ""
    } 
  }
);

// ==================== Queries to Get IDs for Testing ====================

// Get all students with their IDs
print("\n=== Students ===");
db.users.find({ role: "student" }, { 
  _id: 1, 
  username: 1, 
  firstName: 1, 
  lastName: 1 
}).forEach(printjson);

// Get all courses with their IDs
print("\n=== Courses ===");
db.courses.find({}, { 
  _id: 1, 
  courseCode: 1, 
  courseName: 1 
}).forEach(printjson);

// Get all enrollments with student and course info
print("\n=== Enrollments ===");
db.enrollments.find({}).forEach(function(enrollment) {
  var student = db.users.findOne({ _id: enrollment.userId });
  var course = db.courses.findOne({ _id: enrollment.courseId });
  
  print("\nEnrollment ID: " + enrollment._id);
  print("Student: " + (student ? student.firstName + " " + student.lastName : "Unknown"));
  print("Course: " + (course ? course.courseCode : "Unknown"));
  print("Status: " + enrollment.status);
  print("Grade: " + (enrollment.grade || "Not graded"));
  print("Score: " + (enrollment.score || "N/A"));
  print("---");
});

// ==================== Create Sample Complete Dataset ====================
// This creates a complete test scenario with students, courses, and enrollments with grades

// Sample implementation (modify based on your existing data):
/*
// 1. Get a student ID
var studentId = db.users.findOne({ role: "student" })._id;
print("Student ID: " + studentId);

// 2. Get some course IDs
var courses = db.courses.find().limit(4).toArray();
print("Found " + courses.length + " courses");

// 3. Create enrollments with grades
var grades = [
  { score: 92, grade: "A", comments: "Excellent work!" },
  { score: 85, grade: "B", comments: "Good performance" },
  { score: 78, grade: "C", comments: "Satisfactory" },
  { score: 88, grade: "B", comments: "Very good work" }
];

courses.forEach(function(course, index) {
  var enrollment = {
    userId: studentId,
    courseId: course._id,
    semester: "Spring 2025",
    enrollmentDate: new Date(),
    status: "active",
    score: grades[index].score,
    grade: grades[index].grade,
    gradeComments: grades[index].comments,
    gradedAt: new Date()
  };
  
  db.enrollments.insertOne(enrollment);
  print("Created enrollment for " + course.courseCode);
});

// 4. Verify GPA calculation
var enrollments = db.enrollments.find({ userId: studentId }).toArray();
var totalPoints = 0;
var totalCredits = 0;

enrollments.forEach(function(e) {
  var course = db.courses.findOne({ _id: e.courseId });
  var credits = course.credits || 3;
  var gradePoint = { "A": 4.0, "B": 3.0, "C": 2.0, "D": 1.0, "F": 0.0 }[e.grade] || 0;
  totalPoints += gradePoint * credits;
  totalCredits += credits;
});

var gpa = totalPoints / totalCredits;
print("\nCalculated GPA: " + gpa.toFixed(2));
*/

// ==================== Grade Distribution Report ====================
// Get grade distribution across all enrollments

print("\n=== Grade Distribution ===");
db.enrollments.aggregate([
  { 
    $match: { 
      grade: { $exists: true, $ne: null, $ne: "" } 
    } 
  },
  { 
    $group: { 
      _id: "$grade", 
      count: { $sum: 1 } 
    } 
  },
  { 
    $sort: { _id: 1 } 
  }
]).forEach(function(result) {
  print(result._id + ": " + result.count + " students");
});

// ==================== Average Score by Course ====================

print("\n=== Average Score by Course ===");
db.enrollments.aggregate([
  { 
    $match: { 
      score: { $exists: true, $ne: null } 
    } 
  },
  { 
    $lookup: {
      from: "courses",
      localField: "courseId",
      foreignField: "_id",
      as: "course"
    }
  },
  { 
    $unwind: "$course" 
  },
  { 
    $group: { 
      _id: "$course.courseCode",
      courseName: { $first: "$course.courseName" },
      averageScore: { $avg: "$score" },
      enrollmentCount: { $sum: 1 }
    } 
  },
  { 
    $sort: { averageScore: -1 } 
  }
]).forEach(function(result) {
  print(result._id + " (" + result.courseName + "): " + 
        result.averageScore.toFixed(2) + " avg, " + 
        result.enrollmentCount + " students");
});

print("\n=== Setup Complete ===");
