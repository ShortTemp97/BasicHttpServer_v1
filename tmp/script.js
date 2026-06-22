function sayHello() {
    alert("Hello from JavaScript!");
}

// Fetch and display files when page loads
async function loadFiles() {
    try {
        const response = await fetch('/dummy/home/api/files');
        if (!response.ok) {
            throw new Error('Failed to fetch files');
        }
        const files = await response.json();
        
        const list = document.getElementById('file-list');
        list.innerHTML = ''; // Clear "Loading..."
        
        files.forEach(file => {
            const li = document.createElement('li');
            const icon = file.isDirectory ? '📁' : '📄';
            li.textContent = `${icon} ${file.name}`;
            list.appendChild(li);
        });
    } catch (error) {
        console.error('Error loading files:', error);
        document.getElementById('file-list').textContent = 'Error loading files';
    }
}

// Load files when page loads
document.addEventListener('DOMContentLoaded', loadFiles);