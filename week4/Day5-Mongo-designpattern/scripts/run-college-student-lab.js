const college = db.getSiblingDB("college");
const students = college.students;
const courses = college.courses;
const enrollments = college.enrollments;

function show(label, value) {
  print("\n" + label);
  printjson(value);
}

function studentIds(cursor) {
  return cursor.sort({ studentId: 1 }).map((student) => student.studentId);
}

show("Setup: collections", college.getCollectionNames().sort());
show("Setup: product validator", college.getCollectionInfos({ name: "students" })[0].options.validator);
try {
  students.insertOne({ studentId: "S999", name: { first: "Test", last: "User" }, email: "test@college.edu", department: "CSE", year: 6 });
  show("Setup: invalid year rejected", "Unexpectedly accepted");
} catch (error) {
  show("Setup: invalid year rejected", { code: error.code, message: error.message });
}

show("Read: all student IDs", studentIds(students.find({}, { _id: 0, studentId: 1 })));
show("Read: S103", students.findOne({ studentId: "S103" }, { _id: 0 }));
show("Read: IT students", studentIds(students.find({ department: "IT" }, { _id: 0, studentId: 1 })));
show("Read: students in Bengaluru", studentIds(students.find({ "address.city": "Bengaluru" }, { _id: 0, studentId: 1 })));

show("Create S109", students.insertOne({ studentId: "S109", name: { first: "Ishaan", last: "Verma" }, email: "ishaan@college.edu", age: 20, department: "CIVIL", year: 2, gpa: 7.0, skills: ["AutoCAD"], address: { city: "Pune", state: "Maharashtra" } }));
show("Set phone", students.updateOne({ studentId: "S109" }, { $set: { phone: "98450 12345" } }));
show("Increment GPA", students.updateOne({ studentId: "S109" }, { $inc: { gpa: 0.5 } }));
show("Push skill", students.updateOne({ studentId: "S109" }, { $push: { skills: "Revit" } }));
show("Add duplicate skill with addToSet", students.updateOne({ studentId: "S109" }, { $addToSet: { skills: "Revit" } }));
show("Unset phone", students.updateOne({ studentId: "S109" }, { $unset: { phone: "" } }));
show("Rename nested address field", students.updateOne({ studentId: "S109" }, { $rename: { "address.city": "address.town" } }));
show("Set all current students active", students.updateMany({}, { $set: { status: "active" } }));
show("Upsert CV101", courses.updateOne({ courseCode: "CV101" }, { $set: { title: "Surveying", department: "CIVIL", credits: 3 } }, { upsert: true }));
show("Create temporary S109 enrollment", enrollments.insertOne({ studentId: "S109", courseCode: "CV101", semester: "2026-ODD", marks: 70, grade: "B" }));
show("Delete S109", students.deleteOne({ studentId: "S109" }));
show("Delete S109 enrollments", enrollments.deleteMany({ studentId: "S109" }));
show("Delete CV101", courses.deleteOne({ courseCode: "CV101" }));
show("Check counts after cleanup", { students: students.countDocuments(), courses: courses.countDocuments(), enrollments: enrollments.countDocuments() });

show("Comparison eq CSE", studentIds(students.find({ department: { $eq: "CSE" } }, { _id: 0, studentId: 1 })));
show("Comparison ne CSE", studentIds(students.find({ department: { $ne: "CSE" } }, { _id: 0, studentId: 1 })));
show("Comparison gpa gt 8.5", studentIds(students.find({ gpa: { $gt: 8.5 } }, { _id: 0, studentId: 1 })));
show("Comparison age gte 20", studentIds(students.find({ age: { $gte: 20 } }, { _id: 0, studentId: 1 })));
show("Comparison gpa lt 7", studentIds(students.find({ gpa: { $lt: 7 } }, { _id: 0, studentId: 1 })));
show("Comparison year lte 1", studentIds(students.find({ year: { $lte: 1 } }, { _id: 0, studentId: 1 })));
show("Comparison department in IT/ECE", studentIds(students.find({ department: { $in: ["IT", "ECE"] } }, { _id: 0, studentId: 1 })));
show("Comparison address city nin Bengaluru/Mumbai", studentIds(students.find({ "address.city": { $nin: ["Bengaluru", "Mumbai"] } }, { _id: 0, studentId: 1 })));
show("Logical and CSE GPA >= 8", studentIds(students.find({ $and: [{ department: "CSE" }, { gpa: { $gte: 8 } }] }, { _id: 0, studentId: 1 })));
show("Logical or year 1 or GPA > 9", studentIds(students.find({ $or: [{ year: 1 }, { gpa: { $gt: 9 } }] }, { _id: 0, studentId: 1 })));
show("Logical not GPA >= 7", studentIds(students.find({ gpa: { $not: { $gte: 7 } } }, { _id: 0, studentId: 1 })));
show("Logical nor CSE or scholarship true", studentIds(students.find({ $nor: [{ department: "CSE" }, { scholarship: true }] }, { _id: 0, studentId: 1 })));
show("Element scholarship missing", studentIds(students.find({ scholarship: { $exists: false } }, { _id: 0, studentId: 1 })));
show("Element numeric GPA", studentIds(students.find({ gpa: { $type: "number" } }, { _id: 0, studentId: 1 })));
show("Array has Python", studentIds(students.find({ skills: "Python" }, { _id: 0, studentId: 1 })));
show("Array has Java and MongoDB", studentIds(students.find({ skills: { $all: ["Java", "MongoDB"] } }, { _id: 0, studentId: 1 })));
show("Array with exactly one skill", studentIds(students.find({ skills: { $size: 1 } }, { _id: 0, studentId: 1 })));
show("Array element begins J", studentIds(students.find({ skills: { $elemMatch: { $regex: "^J" } } }, { _id: 0, studentId: 1 })));
show("Regex last name begins r", studentIds(students.find({ "name.last": { $regex: "^r", $options: "i" } }, { _id: 0, studentId: 1 })));
show("Projection all names and GPA", students.find({}, { _id: 0, studentId: 1, "name.first": 1, gpa: 1 }).sort({ studentId: 1 }).toArray());
show("Top 3 GPA", students.find({}, { _id: 0, studentId: 1, gpa: 1 }).sort({ gpa: -1, studentId: 1 }).limit(3).toArray());
show("Second page, three rows", studentIds(students.find({}, { _id: 0, studentId: 1 }).sort({ studentId: 1 }).skip(3).limit(3)));
show("Fourth-year count", students.countDocuments({ year: 4 }));
show("Distinct departments", students.distinct("department").sort());

show("Unique studentId index", students.createIndex({ studentId: 1 }, { unique: true }));
show("Department/GPA compound index", students.createIndex({ department: 1, gpa: -1 }));
show("Indexes", students.getIndexes().map((index) => ({ name: index.name, key: index.key, unique: index.unique || false })));
show("Indexed CSE plan", students.find({ department: "CSE" }).sort({ gpa: -1 }).explain("executionStats").executionStats);
try {
  students.insertOne({ studentId: "S101", name: { first: "Dup", last: "Test" }, email: "dup@college.edu", department: "CSE", year: 1 });
  show("Duplicate key rejected", "Unexpectedly accepted");
} catch (error) {
  show("Duplicate key rejected", { code: error.code, codeName: error.codeName });
}

show("Average GPA by department", students.aggregate([
  { $group: { _id: "$department", avgGpa: { $avg: "$gpa" }, students: { $sum: 1 } } },
  { $sort: { avgGpa: -1 } },
  { $project: { _id: 0, department: "$_id", students: 1, avgGpa: { $round: ["$avgGpa", 2] } } }
]).toArray());
show("Average marks by course", enrollments.aggregate([
  { $group: { _id: "$courseCode", avgMarks: { $avg: "$marks" }, enrolled: { $sum: 1 } } },
  { $lookup: { from: "courses", localField: "_id", foreignField: "courseCode", as: "course" } },
  { $unwind: "$course" },
  { $project: { _id: 0, course: "$course.title", enrolled: 1, avgMarks: { $round: ["$avgMarks", 1] } } },
  { $sort: { avgMarks: -1, course: 1 } }
]).toArray());
show("S101 transcript", enrollments.aggregate([
  { $match: { studentId: "S101" } },
  { $lookup: { from: "courses", localField: "courseCode", foreignField: "courseCode", as: "c" } },
  { $unwind: "$c" },
  { $project: { _id: 0, courseCode: 1, title: "$c.title", credits: "$c.credits", marks: 1, grade: 1 } }
]).toArray());

show("Practice year 2/3 and GPA >= 8", studentIds(students.find({ year: { $in: [2, 3] }, gpa: { $gte: 8 } }, { _id: 0, studentId: 1 })));
show("Practice no scholarship", studentIds(students.find({ scholarship: { $ne: true } }, { _id: 0, studentId: 1 })));
show("Practice CSE MongoDB skill", studentIds(students.find({ department: "CSE", skills: "MongoDB" }, { _id: 0, studentId: 1 })));
show("Practice top two IT students", students.find({ department: "IT" }, { _id: 0, "name.first": 1, gpa: 1 }).sort({ gpa: -1 }).limit(2).toArray());
show("Practice enrollments below 60", enrollments.countDocuments({ marks: { $lt: 60 } }));
show("Practice mark ECE lab", students.updateMany({ department: "ECE" }, { $set: { lab: "Electronics Lab" } }));
show("Practice courses with four credits", courses.find({ credits: 4 }, { _id: 0, courseCode: 1, title: 1 }).sort({ courseCode: 1 }).toArray());
show("Practice grade counts", enrollments.aggregate([
  { $group: { _id: "$grade", count: { $sum: 1 } } },
  { $sort: { count: -1, _id: 1 } }
]).toArray());
