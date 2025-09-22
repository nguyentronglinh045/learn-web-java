// Category Form Specific JavaScript

document.addEventListener('DOMContentLoaded', function () {
  initializeCharacterCounters();
  initializeImageUploadEnhancements();
  initializeFormAutoSave();
});

/**
 * Initialize character counters for form fields
 */
function initializeCharacterCounters() {
  // Name field counter
  const nameInput = document.getElementById('name');
  if (nameInput) {
    createCharacterCounter(nameInput, 100);
  }

  // Description field counter
  const descriptionInput = document.getElementById('description');
  if (descriptionInput) {
    createCharacterCounter(descriptionInput, 500);
  }
}

/**
 * Create character counter for input field
 */
function createCharacterCounter(field, maxLength) {
  const counter = document.createElement('div');
  counter.className = 'character-counter text-muted small mt-1';
  counter.style.textAlign = 'right';

  // Insert counter after the field
  field.parentNode.insertBefore(counter, field.nextSibling);

  // Update counter function
  function updateCounter() {
    const currentLength = field.value.length;
    const remaining = maxLength - currentLength;

    counter.textContent = `${currentLength}/${maxLength} characters`;

    if (remaining < 20) {
      counter.className = 'character-counter text-warning small mt-1';
    } else if (remaining < 0) {
      counter.className = 'character-counter text-danger small mt-1';
    } else {
      counter.className = 'character-counter text-muted small mt-1';
    }
  }

  // Initial update
  updateCounter();

  // Update on input
  field.addEventListener('input', updateCounter);
}

/**
 * Initialize enhanced image upload features
 */
function initializeImageUploadEnhancements() {
  const imageInput = document.getElementById('image');
  if (!imageInput) return;

  // Add image format information
  addImageFormatInfo(imageInput);

  // Add image compression option for large files
  imageInput.addEventListener('change', function (e) {
    const file = e.target.files[0];
    if (file && file.size > 2 * 1024 * 1024) { // > 2MB
      showImageCompressionOption(file);
    }
  });
}

/**
 * Add image format information
 */
function addImageFormatInfo(imageInput) {
  const infoDiv = document.createElement('div');
  infoDiv.className = 'image-format-info mt-2 p-2 bg-light rounded';
  infoDiv.innerHTML = `
        <small class="text-muted">
            <strong>Supported formats:</strong>
            <span class="badge bg-secondary ms-1">JPG</span>
            <span class="badge bg-secondary ms-1">JPEG</span>
            <span class="badge bg-secondary ms-1">PNG</span>
            <span class="badge bg-secondary ms-1">GIF</span>
            <br>
            <strong>Recommended:</strong> PNG for graphics, JPG for photos. Max size: 5MB
        </small>
    `;

  // Insert after the file input
  imageInput.parentNode.insertBefore(infoDiv, imageInput.nextSibling);
}

/**
 * Show image compression option for large files
 */
function showImageCompressionOption(file) {
  const compressionDiv = document.createElement('div');
  compressionDiv.className = 'image-compression-option mt-2 p-3 bg-warning bg-opacity-10 border border-warning rounded';
  compressionDiv.innerHTML = `
        <div class="d-flex align-items-center">
            <i class="fas fa-exclamation-triangle text-warning me-2"></i>
            <div class="flex-grow-1">
                <strong>Large file detected</strong><br>
                <small>File size: ${formatFileSize(file.size)}. Consider compressing for better performance.</small>
            </div>
            <button type="button" class="btn btn-sm btn-warning" onclick="compressImage('${file.name}')">
                Compress
            </button>
        </div>
    `;

  // Remove existing compression options
  const existing = document.querySelector('.image-compression-option');
  if (existing) {
    existing.remove();
  }

  // Insert after image preview
  const imagePreview = document.getElementById('imagePreview');
  if (imagePreview) {
    imagePreview.parentNode.insertBefore(compressionDiv, imagePreview.nextSibling);
  }
}

/**
 * Compress image (placeholder - would need actual compression library)
 */
function compressImage(filename) {
  // This would integrate with a library like browser-image-compression
  showAlert('Image compression feature coming soon!', 'info');
}

/**
 * Initialize form auto-save functionality
 */
function initializeFormAutoSave() {
  const form = document.getElementById('categoryForm');
  if (!form) return;

  const autoSaveKey = 'category_form_autosave_' + (form.querySelector('input[name="id"]')?.value || 'new');

  // Load saved data
  loadAutoSavedData(autoSaveKey);

  // Save data on input
  const inputs = form.querySelectorAll('input[type="text"], textarea, input[type="checkbox"]');
  inputs.forEach(function (input) {
    input.addEventListener('input', function () {
      saveFormData(autoSaveKey);
    });
  });

  // Clear auto-save on successful submission
  form.addEventListener('submit', function () {
    clearAutoSavedData(autoSaveKey);
  });

  // Show auto-save indicator
  createAutoSaveIndicator();
}

/**
 * Save form data to localStorage
 */
function saveFormData(key) {
  const form = document.getElementById('categoryForm');
  const data = {};

  // Save text inputs and textareas
  const textInputs = form.querySelectorAll('input[type="text"], textarea');
  textInputs.forEach(function (input) {
    if (input.name) {
      data[input.name] = input.value;
    }
  });

  // Save checkboxes
  const checkboxes = form.querySelectorAll('input[type="checkbox"]');
  checkboxes.forEach(function (checkbox) {
    if (checkbox.name) {
      data[checkbox.name] = checkbox.checked;
    }
  });

  // Save timestamp
  data._timestamp = new Date().toISOString();

  try {
    localStorage.setItem(key, JSON.stringify(data));
    showAutoSaveIndicator('saved');
  } catch (e) {
    console.warn('Could not save form data:', e);
  }
}

/**
 * Load auto-saved data
 */
function loadAutoSavedData(key) {
  try {
    const savedData = localStorage.getItem(key);
    if (!savedData) return;

    const data = JSON.parse(savedData);

    // Check if data is recent (within 24 hours)
    const saveTime = new Date(data._timestamp);
    const now = new Date();
    const hoursDiff = (now - saveTime) / (1000 * 60 * 60);

    if (hoursDiff > 24) {
      localStorage.removeItem(key);
      return;
    }

    // Restore form data
    Object.keys(data).forEach(function (fieldName) {
      if (fieldName === '_timestamp') return;

      const field = document.querySelector(`[name="${fieldName}"]`);
      if (field) {
        if (field.type === 'checkbox') {
          field.checked = data[fieldName];
        } else {
          field.value = data[fieldName];
        }
      }
    });

    // Show restoration notice
    showAutoSaveNotice(saveTime);

  } catch (e) {
    console.warn('Could not load auto-saved data:', e);
    localStorage.removeItem(key);
  }
}

/**
 * Clear auto-saved data
 */
function clearAutoSavedData(key) {
  try {
    localStorage.removeItem(key);
  } catch (e) {
    console.warn('Could not clear auto-saved data:', e);
  }
}

/**
 * Create auto-save indicator
 */
function createAutoSaveIndicator() {
  const indicator = document.createElement('div');
  indicator.id = 'autoSaveIndicator';
  indicator.className = 'auto-save-indicator';
  indicator.style.cssText = `
        position: fixed;
        bottom: 20px;
        right: 20px;
        background: #28a745;
        color: white;
        padding: 8px 12px;
        border-radius: 4px;
        font-size: 12px;
        z-index: 1000;
        display: none;
        transition: all 0.3s ease;
    `;

  document.body.appendChild(indicator);
}

/**
 * Show auto-save indicator
 */
function showAutoSaveIndicator(type = 'saving') {
  const indicator = document.getElementById('autoSaveIndicator');
  if (!indicator) return;

  if (type === 'saving') {
    indicator.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Saving...';
    indicator.style.background = '#17a2b8';
  } else if (type === 'saved') {
    indicator.innerHTML = '<i class="fas fa-check"></i> Saved';
    indicator.style.background = '#28a745';
  }

  indicator.style.display = 'block';

  setTimeout(function () {
    indicator.style.display = 'none';
  }, 2000);
}

/**
 * Show auto-save restoration notice
 */
function showAutoSaveNotice(saveTime) {
  const notice = document.createElement('div');
  notice.className = 'alert alert-info alert-dismissible fade show';
  notice.innerHTML = `
        <i class="fas fa-info-circle"></i>
        <strong>Form data restored</strong> from ${saveTime.toLocaleString()}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

  // Insert at top of form
  const form = document.getElementById('categoryForm');
  if (form) {
    form.parentNode.insertBefore(notice, form);
  }
}

/**
 * Enhanced file size formatting
 */
function formatFileSize(bytes) {
  if (bytes === 0) return '0 Bytes';

  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

/**
 * Add CSS for auto-save styles
 */
function addAutoSaveStyles() {
  const style = document.createElement('style');
  style.textContent = `
        .character-counter {
            font-size: 0.75rem;
            margin-top: 0.25rem;
        }
        
        .image-format-info {
            background-color: #f8f9fa !important;
        }
        
        .image-compression-option {
            animation: slideIn 0.3s ease;
        }
        
        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .auto-save-indicator {
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
    `;

  document.head.appendChild(style);
}

// Add styles when script loads
addAutoSaveStyles();