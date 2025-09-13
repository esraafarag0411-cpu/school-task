const apiBase = "http://localhost:8080";

// Add a new course input row
document.getElementById("addCourseBtn").addEventListener("click", function() {
    const container = document.getElementById("coursesContainer");
    const div = document.createElement("div");
    div.className = "course";
    div.innerHTML = `
        <input type="text" placeholder="Course Name" class="courseName" required>
        <input type="number" placeholder="Grade" class="courseGrade" required>
    `;
    container.appendChild(div);
});

// Handle form submission to add a new student
document.getElementById("studentForm").addEventListener("submit", function(e){
    e.preventDefault();

    // Get student name and age
    const name = document.getElementById("name").value;
    const age = parseInt(document.getElementById("age").value);

    // Get all course inputs
    const coursesElems = document.querySelectorAll(".course");
    const courses = Array.from(coursesElems).map(c => ({
        courseName: c.querySelector(".courseName").value,
        grade: parseFloat(c.querySelector(".courseGrade").value)
    }));

    // Prepare student data object
    const studentData = { name, age, courses };

    // Send POST request to backend
    fetch(apiBase + "/students", {
        method: "POST",
        headers: {"Content-Type":"application/json"},
        body: JSON.stringify(studentData)
    })
    .then(res => res.json())
    .then(() => {
        // Reload students table after adding
        loadStudents();

        // Reset the form
        document.getElementById("studentForm").reset();
        document.getElementById("coursesContainer").innerHTML = `<div class="course">
            <input type="text" placeholder="Course Name" class="courseName" required>
            <input type="number" placeholder="Grade" class="courseGrade" required>
        </div>`;
    })
    .catch(err => console.error(err));
});

// Fetch all students from backend and display in table
function loadStudents() {
    fetch(apiBase + "/students")
    .then(res => res.json())
    .then(students => {
        // Sort students by percentage/average descending
        students.sort((a, b) => (b.percentage || 0) - (a.percentage || 0));

        const tbody = document.querySelector("#studentTable tbody");
        tbody.innerHTML = "";

        // Populate table rows
        students.forEach(s => {
            const coursesText = s.courses ? s.courses.map(c => c.courseName + ": " + c.grade).join(", ") : "No courses";
            const avgText = s.average !== null ? s.average.toFixed(2) : 0;

            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${s.id}</td>
                <td>${s.name}</td>
                <td>${s.age}</td>
                <td>${avgText}</td>
                <td>${coursesText}</td>
            `;
            tbody.appendChild(tr);
        });
    });
}

// Load students when page loads
loadStudents();
