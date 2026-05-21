const BASE_URL = "http://localhost:8080";

// CACHES
let studentsCache = [];
let teachersCache = [];
let coursesCache = [];

// DOM Elements
let totalStudents = null;
let totalTeachers = null;
let totalCourses = null;
let studentContainer = null;

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {
    totalStudents = document.getElementById('totalStudents');
    totalTeachers = document.getElementById('totalTeachers');
    totalCourses = document.getElementById('totalCourses');
    studentContainer = document.getElementById('studentContainer');
    
    loadInitialData();
});

// Load all initial data
function loadInitialData() {
    loadStudents();
    loadTeachers();
    loadCourses();
    renderStatistics();
}

// ==================== LOAD DATA ====================

function loadStudents() {
    fetch(`${BASE_URL}/students`)
        .then(res => res.json())
        .then(data => {
            studentsCache = data;
            renderStatistics();
            renderStudents();
        })
        .catch(err => {
            console.error('Error loading students:', err);
            if(totalStudents) totalStudents.innerText = '0';
        });
}

function loadTeachers() {
    fetch(`${BASE_URL}/teachers`)
        .then(res => res.json())
        .then(data => {
            teachersCache = data;
            renderStatistics();
        })
        .catch(err => {
            console.error('Error loading teachers:', err);
            if(totalTeachers) totalTeachers.innerText = '0';
        });
}

function loadCourses() {
    fetch(`${BASE_URL}/courses`)
        .then(res => res.json())
        .then(data => {
            coursesCache = data;
            renderStatistics();
        })
        .catch(err => {
            console.error('Error loading courses:', err);
            if(totalCourses) totalCourses.innerText = '0';
        });
}

// ==================== RENDER ====================

function renderStatistics() {
    if(totalStudents) totalStudents.innerText = studentsCache.length;
    if(totalTeachers) totalTeachers.innerText = teachersCache.length;
    if(totalCourses) totalCourses.innerText = coursesCache.length;
    
    renderGenderChart();
    renderDepartmentChart();
}

function renderStudents() {
    if (!studentContainer) return;
    
    studentContainer.innerHTML = "";
    
    studentsCache.forEach(student => {
        studentContainer.innerHTML += `
        <div class="bg-slate-800 p-6 rounded-3xl">
            <h2 class="text-2xl font-bold">${student.name || 'N/A'}</h2>
            <p class="text-gray-400">${student.studentId || 'N/A'}</p>
            <p class="text-gray-400">${student.department || 'N/A'}</p>
            <p class="text-gray-400">${student.email || 'N/A'}</p>
            <p class="text-green-400">${student.status || 'N/A'}</p>
        </div>`;
    });
}

function renderGenderChart() {
    const chartCanvas = document.getElementById('genderChart');
    if (!chartCanvas) return;
    
    const male = studentsCache.filter(s => s.gender === 'Male').length;
    const female = studentsCache.filter(s => s.gender === 'Female').length;

    new Chart(chartCanvas, {
        type: 'pie',
        data: {
            labels: ['Male', 'Female'],
            datasets: [{
                data: [male, female],
                backgroundColor: ['#3b82f6', '#ec4899']
            }]
        },
        options: {responsive: true, maintainAspectRatio: true, plugins: {legend: {labels: {color: '#94a3b8'}}}}
    });
}

function renderDepartmentChart() {
    const chartCanvas = document.getElementById('departmentChart');
    if (!chartCanvas) return;
    
    const counts = {};
    studentsCache.forEach(s => {
        counts[s.department] = (counts[s.department] || 0) + 1;
    });

    new Chart(chartCanvas, {
        type: 'bar',
        data: {
            labels: Object.keys(counts),
            datasets: [{
                label: 'Students',
                data: Object.values(counts),
                backgroundColor: '#3b82f6'
            }]
        },
        options: {
            responsive: true, 
            maintainAspectRatio: true, 
            plugins: {legend: {labels: {color: '#94a3b8'}}},
            scales: {y: {ticks: {color: '#94a3b8'}}, x: {ticks: {color: '#94a3b8'}}}
        }
    });
}

// ==================== FILTER ====================

function filterDepartment() {
    const deptFilter = document.getElementById('deptFilter');
    if (!deptFilter) return;
    
    const dep = deptFilter.value;
    if(!dep) {
        loadStudents();
        return;
    }

    const filtered = studentsCache.filter(s => s.department === dep);
    renderFilteredStudents(filtered);
}

function filterStatus() {
    const statusFilter = document.getElementById('statusFilter');
    if (!statusFilter) return;
    
    const status = statusFilter.value;
    if(!status) {
        loadStudents();
        return;
    }

    const filtered = studentsCache.filter(s => s.status === status);
    renderFilteredStudents(filtered);
}

function renderFilteredStudents(data) {
    if (!studentContainer) return;
    
    studentContainer.innerHTML = "";
    data.forEach(student => {
        studentContainer.innerHTML += `
        <div class="bg-slate-800 p-6 rounded-3xl">
            <h2 class="text-2xl font-bold">${student.name}</h2>
            <p>${student.studentId}</p>
            <p>${student.department}</p>
            <p>${student.status}</p>
        </div>`;
    });
}

// ==================== NAVIGATION ====================

function showSection(section) {
    // Hide all sections
    const sections = document.querySelectorAll('[id$="Section"]');
    sections.forEach(s => s.style.display = 'none');
    
    // Remove active class from all nav buttons
    const navButtons = document.querySelectorAll('[id^="nav-"]');
    navButtons.forEach(b => b.classList.remove('active-nav'));
    
    // Show selected section
    const selectedSection = document.getElementById(section + 'Section');
    if (selectedSection) {
        selectedSection.style.display = 'block';
    }
    
    // Add active class to selected nav button
    const selectedButton = document.getElementById('nav-' + section);
    if (selectedButton) {
        selectedButton.classList.add('active-nav');
    }
    
    // Reload data when switching sections
    if (section === 'students') loadStudents();
    if (section === 'teachers') loadTeachers();
    if (section === 'courses') loadCourses();
}

// ==================== LOGOUT ====================

function logout() {
    if (confirm('Are you sure you want to logout?')) {
        localStorage.removeItem('adminToken');
        window.location.href = 'login.html';
    }
}

// Refresh all data
function refreshAllData() {
    loadStudents();
    loadTeachers();
    loadCourses();
    alert('Data refreshed');
}

// Set refresh interval (every 30 seconds)
setInterval(loadInitialData, 30000);
loadCourses();