const BASE_URL = "http://localhost:8080";

    const filtered = studentsCache.filter(s => s.department === dep);

    renderFilteredStudents(filtered);


function filterStatus() {

    const status = statusFilter.value;

    if(!status) {
        loadStudents();
        return;
    }

    const filtered = studentsCache.filter(s => s.status === status);

    renderFilteredStudents(filtered);
}

function renderFilteredStudents(data) {

    const container = document.getElementById('studentContainer');

    container.innerHTML = "";

    data.forEach(student => {

        container.innerHTML += `
        <div class="bg-slate-800 p-6 rounded-3xl">
            <h2 class="text-2xl font-bold">${student.name}</h2>
            <p>${student.department}</p>
            <p>${student.status}</p>
        </div>`;
    });
}

function renderStatistics() {

    totalStudents.innerText = studentsCache.length;
    totalTeachers.innerText = teachersCache.length;
    totalCourses.innerText = coursesCache.length;

    renderGenderChart();
    renderDepartmentChart();
}

function renderGenderChart() {

    const male = studentsCache.filter(s => s.gender === 'Male').length;
    const female = studentsCache.filter(s => s.gender === 'Female').length;

    new Chart(document.getElementById('genderChart'), {
        type: 'pie',
        data: {
            labels: ['Male', 'Female'],
            datasets: [{
                data: [male, female],
                backgroundColor: ['#3b82f6', '#ec4899']
            }]
        }
    });
}

function renderDepartmentChart() {

    const counts = {};

    studentsCache.forEach(s => {

        counts[s.department] = (counts[s.department] || 0) + 1;
    });

    new Chart(document.getElementById('departmentChart'), {
        type: 'bar',
        data: {
            labels: Object.keys(counts),
            datasets: [{
                data: Object.values(counts)
            }]
        }
    });
}

loadStudents();
loadTeachers();
loadCourses();