const BASE_URL = "http://localhost:8080";

let currentRoutineId = null;
let currentRoutine = null;  // Store full routine object to access department
let currentSlotId = null;
let routinesCache = [];
let coursesCache = [];
let teachersCache = [];
let routineSlotsCache = [];
let departmentCoursesCache = [];  // Cache for filtered courses

// Days of the week in order
const DAYS = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"];

// Time slots (8:00 AM to 4:00 PM)
const TIME_SLOTS = [
    { start: "08:00", end: "09:30", label: "08:00-09:30" },
    { start: "09:30", end: "11:00", label: "09:30-11:00" },
    { start: "11:00", end: "12:30", label: "11:00-12:30" },
    { start: "12:30", end: "13:30", label: "12:30-13:30" },
    { start: "13:30", end: "15:00", label: "13:30-15:00" },
    { start: "15:00", end: "16:30", label: "15:00-16:30" },
];

// ==================== INITIALIZATION ====================

document.addEventListener('DOMContentLoaded', () => {
    console.log('Initializing Routine Manager...');
    loadTeachers();
    loadCourses();
    loadRoutines();
});

// ==================== ROUTINE OPERATIONS ====================

function loadRoutines() {
    fetch(`${BASE_URL}/routines`)
        .then(res => res.json())
        .then(data => {
            routinesCache = data;
            updateRoutineSelect();
        })
        .catch(err => {
            console.error('Error loading routines:', err);
            alert('Failed to load routines');
        });
}

function updateRoutineSelect() {
    const select = document.getElementById('routineSelect');
    const currentValue = select.value;
    
    select.innerHTML = '<option value="">-- Select a Routine --</option>';
    
    routinesCache.forEach(routine => {
        const option = document.createElement('option');
        option.value = routine.id;
        option.textContent = `${routine.routineName} (${routine.semester} - ${routine.department})`;
        select.appendChild(option);
    });

    select.value = currentValue;
}

function loadSchedule() {
    const routineId = document.getElementById('routineSelect').value;
    
    if (!routineId) {
        document.getElementById('scheduleContainer').innerHTML = '<p class="text-gray-400">Please select a routine</p>';
        document.getElementById('deleteRoutineBtn').style.display = 'none';
        return;
    }

    console.log('Loading schedule for routine:', routineId);
    currentRoutineId = routineId;
    
    // Fetch routine details to get department
    fetch(`${BASE_URL}/routines/${routineId}`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch routine');
            return res.json();
        })
        .then(routine => {
            console.log('Routine loaded:', routine);
            currentRoutine = routine;  // Store full routine object
            document.getElementById('deleteRoutineBtn').style.display = 'inline-block';
            
            // Load courses by department
            loadCoursesByDepartment(routine.department);
            
            // Load schedule slots
            return fetch(`${BASE_URL}/routines/${routineId}/slots`);
        })
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch slots');
            return res.json();
        })
        .then(data => {
            console.log('Slots loaded:', data);
            routineSlotsCache = data || [];
            
            // Check if slots match current DAYS
            if (routineSlotsCache.length > 0) {
                const slotDays = new Set(routineSlotsCache.map(s => s.dayOfWeek));
                const expectedDays = new Set(DAYS);
                
                // If slots don't match expected days, recreate them
                if (slotDays.size !== expectedDays.size || 
                    ![...slotDays].every(day => expectedDays.has(day))) {
                    console.log('Slots mismatch detected. Old days:', slotDays, 'Expected days:', expectedDays);
                    console.log('Recreating slots with correct days...');
                    recreateScheduleSlots(currentRoutineId);
                } else {
                    renderScheduleGrid();
                }
            } else if (routineSlotsCache.length === 0) {
                console.log('No slots found, creating slots for routine');
                createSlotsForRoutine(currentRoutineId);
            }
        })
        .catch(err => {
            console.error('Error loading schedule:', err);
            alert('Failed to load schedule: ' + err.message);
        });
}

function recreateScheduleSlots(routineId) {
    console.log('Starting to recreate schedule slots for routine:', routineId);
    
    // Fetch all slots to delete
    fetch(`${BASE_URL}/routines/${routineId}/slots`)
        .then(res => res.json())
        .then(slots => {
            console.log('Found', slots.length, 'slots to delete');
            
            // Delete all old slots sequentially
            let deletePromise = Promise.resolve();
            
            slots.forEach(slot => {
                deletePromise = deletePromise.then(() =>
                    fetch(`${BASE_URL}/routines/slots/${slot.id}`, {
                        method: 'DELETE'
                    })
                    .catch(err => {
                        console.error('Error deleting slot', slot.id, ':', err);
                    })
                );
            });
            
            return deletePromise;
        })
        .then(() => {
            console.log('All old slots deleted, creating new slots...');
            createSlotsForRoutine(routineId);
        })
        .catch(err => {
            console.error('Error recreating slots:', err);
            // Try creating new slots anyway
            createSlotsForRoutine(routineId);
        });
}

function createSlotsForRoutine(routineId) {
    console.log('Creating slots for routine:', routineId);
    let slotPromises = [];

    DAYS.forEach(day => {
        TIME_SLOTS.forEach(time => {
            const slotData = {
                dayOfWeek: day,
                startTime: time.start,
                endTime: time.end,
                status: 'UNASSIGNED'
            };

            slotPromises.push(
                fetch(`${BASE_URL}/routines/${routineId}/slots`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(slotData)
                })
                .then(res => {
                    if (!res.ok) {
                        console.error('Error creating slot:', slotData, 'Status:', res.status);
                    }
                    return res.json();
                })
                .catch(err => {
                    console.error('Error creating slot for', day, time.label, ':', err);
                })
            );
        });
    });

    Promise.all(slotPromises)
        .then(results => {
            console.log('All slots created:', results.length);
            // Filter out null/undefined results
            routineSlotsCache = results.filter(r => r !== null && r !== undefined);
            renderScheduleGrid();
        })
        .catch(err => {
            console.error('Error creating slots:', err);
            alert('Error creating schedule slots');
        });
}

// ==================== SCHEDULE RENDERING ====================

function renderScheduleGrid() {
    const container = document.getElementById('scheduleContainer');
    let html = '';

    console.log('Rendering schedule grid with', routineSlotsCache.length, 'slots');

    // Header row - Days
    html += '<div class="time-header"></div>'; // Empty corner
    DAYS.forEach(day => {
        html += `<div class="day-header">${day}</div>`;
    });

    // Time slot rows
    TIME_SLOTS.forEach(timeSlot => {
        html += `<div class="time-header">${timeSlot.label}</div>`;

        DAYS.forEach(day => {
            const slot = routineSlotsCache.find(s => {
                // Handle time format - backend might return HH:mm:ss or HH:mm
                const backendTime = s.startTime;
                const normalizedBackendTime = backendTime ? backendTime.substring(0, 5) : '';
                return s.dayOfWeek === day && normalizedBackendTime === timeSlot.start;
            });

            if (slot) {
                if (slot.course && slot.teacher) {
                    // Assigned class
                    html += `
                        <div class="class-slot assigned" onclick="openEditClassModal(${slot.id}, '${day}', '${timeSlot.label}')">
                            <div style="font-weight: 600; color: #22c55e;">${slot.course.courseCode}</div>
                            <div style="font-size: 11px; color: #86efac;">${slot.teacher.name}</div>
                            <div style="font-size: 10px; color: #a7f3d0; margin-top: 4px;">${slot.room || 'TBD'}</div>
                        </div>
                    `;
                } else {
                    // Unassigned slot (blank)
                    html += `
                        <div class="class-slot blank" onclick="openEditClassModal(${slot.id}, '${day}', '${timeSlot.label}')">
                            <i class="fas fa-plus" style="color: #94a3b8; margin-bottom: 4px;"></i>
                            <span style="color: #94a3b8; font-size: 11px;">Click to assign</span>
                        </div>
                    `;
                }
            } else {
                // Slot not found - should not happen, but provide feedback
                console.warn(`Slot not found for ${day} ${timeSlot.label}`);
                html += `
                    <div class="class-slot" style="background: rgba(200, 0, 0, 0.1); border-color: rgba(200, 0, 0, 0.3); cursor: not-allowed;">
                        <span style="color: #fca5a5; font-size: 10px;">Missing</span>
                    </div>
                `;
            }
        });
    });

    container.innerHTML = html;
    container.style.gridTemplateColumns = `120px repeat(${DAYS.length}, 1fr)`;
}

// ==================== LOAD DATA ====================

function loadCourses() {
    fetch(`${BASE_URL}/courses`)
        .then(res => res.json())
        .then(data => {
            coursesCache = data;
            updateCourseSelect();
        })
        .catch(err => console.error('Error loading courses:', err));
}

function loadCoursesByDepartment(department) {
    console.log('Loading courses for department:', department);
    fetch(`${BASE_URL}/courses/department/${department}`)
        .then(res => {
            if (!res.ok) {
                throw new Error(`HTTP error! status: ${res.status}`);
            }
            return res.json();
        })
        .then(data => {
            console.log('Department courses loaded:', data);
            departmentCoursesCache = data || [];
        })
        .catch(err => {
            console.error('Error loading department courses:', err);
            departmentCoursesCache = [];
        });
}

function loadTeachers() {
    fetch(`${BASE_URL}/teachers`)
        .then(res => res.json())
        .then(data => {
            teachersCache = data;
            updateTeacherSelect();
        })
        .catch(err => {
            console.error('Error loading teachers:', err);
            alert('Failed to load teachers');
        });
}

function updateCourseSelect() {
    const select = document.getElementById('courseSelect');
    select.innerHTML = '<option value="">-- Select Course --</option>';
    
    coursesCache.forEach(course => {
        const option = document.createElement('option');
        option.value = course.id;
        option.textContent = `${course.courseCode} - ${course.title}`;
        select.appendChild(option);
    });
}

function updateTeacherSelect() {
    const select = document.getElementById('teacherSelect');
    select.innerHTML = '<option value="">-- Select Teacher --</option>';
    
    teachersCache.forEach(teacher => {
        const option = document.createElement('option');
        option.value = teacher.id;
        option.textContent = `${teacher.name} (${teacher.department})`;
        select.appendChild(option);
    });
}

// ==================== MODAL OPERATIONS ====================

function openCreateRoutineModal() {
    document.getElementById('createRoutineModal').classList.add('active');
}

function closeCreateRoutineModal() {
    document.getElementById('createRoutineModal').classList.remove('active');
    document.getElementById('routineNameInput').value = '';
    document.getElementById('departmentSelect').value = '';
    document.getElementById('semesterSelect').value = '';
    document.getElementById('yearInput').value = '';
}

function openEditClassModal(slotId, day, timeLabel) {
    currentSlotId = slotId;
    document.getElementById('slotTimeDisplay').value = `${day} - ${timeLabel}`;
    document.getElementById('courseSelect').value = '';
    document.getElementById('teacherSelect').value = '';
    document.getElementById('roomInput').value = '';
    
    // Populate course select with department courses only
    const courseSelect = document.getElementById('courseSelect');
    courseSelect.innerHTML = '<option value="">-- Select Course --</option>';
    
    if (currentRoutine && departmentCoursesCache.length > 0) {
        departmentCoursesCache.forEach(course => {
            const option = document.createElement('option');
            option.value = course.id;
            option.textContent = `${course.courseCode} - ${course.title}`;
            courseSelect.appendChild(option);
        });
    } else {
        const option = document.createElement('option');
        option.value = '';
        option.textContent = currentRoutine ? '-- No courses available for this department --' : '-- Loading courses --';
        option.disabled = true;
        courseSelect.appendChild(option);
    }
    
    // Populate teacher select with all teachers
    const teacherSelect = document.getElementById('teacherSelect');
    teacherSelect.innerHTML = '<option value="">-- Select Teacher --</option>';
    
    if (teachersCache.length > 0) {
        teachersCache.forEach(teacher => {
            const option = document.createElement('option');
            option.value = teacher.id;
            option.textContent = `${teacher.name} (${teacher.department})`;
            teacherSelect.appendChild(option);
        });
    } else {
        const option = document.createElement('option');
        option.value = '';
        option.textContent = '-- Loading teachers --';
        option.disabled = true;
        teacherSelect.appendChild(option);
    }
    
    // Pre-fill if already assigned
    const slot = routineSlotsCache.find(s => s.id === slotId);
    if (slot && slot.course && slot.teacher) {
        document.getElementById('courseSelect').value = slot.course.id;
        document.getElementById('teacherSelect').value = slot.teacher.id;
        document.getElementById('roomInput').value = slot.room || '';
    }
    
    document.getElementById('editClassModal').classList.add('active');
}

function closeEditClassModal() {
    document.getElementById('editClassModal').classList.remove('active');
    currentSlotId = null;
    document.getElementById('courseSelect').innerHTML = '<option value="">-- Select Course --</option>';
}

// ==================== CREATE ROUTINE ====================

function createRoutineAndSlots() {
    const routineName = document.getElementById('routineNameInput').value.trim();
    const department = document.getElementById('departmentSelect').value;
    const semester = document.getElementById('semesterSelect').value;
    const year = document.getElementById('yearInput').value.trim();

    if (!routineName || !department || !semester || !year) {
        alert('Please fill all fields');
        return;
    }

    const routineData = {
        routineName,
        department,
        semester,
        academicYear: year
    };

    console.log('Creating routine:', routineData);

    // Create routine
    fetch(`${BASE_URL}/routines`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(routineData)
    })
    .then(res => {
        if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
        }
        return res.json();
    })
    .then(routine => {
        console.log('Routine created:', routine);
        // Create time slots for each day and time combination
        let slotPromises = [];

        DAYS.forEach(day => {
            TIME_SLOTS.forEach(time => {
                const slotData = {
                    dayOfWeek: day,
                    startTime: time.start,
                    endTime: time.end,
                    status: 'UNASSIGNED'
                };

                slotPromises.push(
                    fetch(`${BASE_URL}/routines/${routine.id}/slots`, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(slotData)
                    })
                    .then(res => {
                        if (!res.ok) {
                            console.error('Error creating slot:', slotData);
                        }
                        return res.json();
                    })
                );
            });
        });

        return Promise.all(slotPromises).then(() => routine);
    })
    .then(routine => {
        console.log('All slots created. Total:', DAYS.length * TIME_SLOTS.length);
        closeCreateRoutineModal();
        loadRoutines();
        // Set the created routine as selected
        setTimeout(() => {
            document.getElementById('routineSelect').value = routine.id;
            loadSchedule();
        }, 500);
        alert('Routine created successfully with ' + (DAYS.length * TIME_SLOTS.length) + ' time slots');
    })
    .catch(err => {
        console.error('Error creating routine:', err);
        alert('Failed to create routine: ' + err.message);
    });
}

// ==================== ASSIGN CLASS TO SLOT ====================

function assignClassToSlot() {
    const courseId = document.getElementById('courseSelect').value;
    const teacherId = document.getElementById('teacherSelect').value;
    const room = document.getElementById('roomInput').value.trim();

    if (!courseId || !teacherId) {
        alert('Please select both course and teacher');
        return;
    }

    console.log('Assigning class - SlotId:', currentSlotId, 'CourseId:', courseId, 'TeacherId:', teacherId);

    const params = new URLSearchParams({
        courseId,
        teacherId,
        room: room || ''
    });

    fetch(`${BASE_URL}/routines/slots/${currentSlotId}/assign?${params}`, {
        method: 'PUT'
    })
    .then(res => {
        if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
        return res.json();
    })
    .then(data => {
        console.log('Class assigned successfully:', data);
        closeEditClassModal();
        loadSchedule();
        alert('Class assigned successfully');
    })
    .catch(err => {
        console.error('Error assigning class:', err);
        alert('Failed to assign class: ' + err.message);
    });
}

// ==================== CLEAR SLOT ====================

function clearSlot() {
    if (!confirm('Are you sure you want to clear this slot?')) {
        return;
    }

    fetch(`${BASE_URL}/routines/slots/${currentSlotId}/unassign`, {
        method: 'PUT'
    })
    .then(res => res.json())
    .then(data => {
        closeEditClassModal();
        loadSchedule();
        alert('Slot cleared successfully');
    })
    .catch(err => {
        console.error('Error clearing slot:', err);
        alert('Failed to clear slot');
    });
}

// ==================== DELETE ROUTINE ====================

function deleteCurrentRoutine() {
    if (!currentRoutineId) {
        alert('Please select a routine first');
        return;
    }

    if (!confirm('Are you sure you want to delete this entire routine? This action cannot be undone.')) {
        return;
    }

    fetch(`${BASE_URL}/routines/${currentRoutineId}`, {
        method: 'DELETE'
    })
    .then(res => {
        currentRoutineId = null;
        loadRoutines();
        document.getElementById('scheduleContainer').innerHTML = '';
        document.getElementById('deleteRoutineBtn').style.display = 'none';
        alert('Routine deleted successfully');
    })
    .catch(err => {
        console.error('Error deleting routine:', err);
        alert('Failed to delete routine');
    });
}

// ==================== REFRESH ====================

function refreshRoutines() {
    loadRoutines();
    loadSchedule();
    alert('Data refreshed');
}

// ==================== CLOSE MODALS ON BACKGROUND CLICK ====================

document.addEventListener('click', (e) => {
    const createModal = document.getElementById('createRoutineModal');
    const editModal = document.getElementById('editClassModal');

    if (e.target === createModal) {
        closeCreateRoutineModal();
    }
    if (e.target === editModal) {
        closeEditClassModal();
    }
});
