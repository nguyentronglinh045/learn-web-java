// Category Management JavaScript

document.addEventListener('DOMContentLoaded', function () {
  // Initialize category management features
  initializeImageUpload();
  initializeFormValidation();
  initializeConfirmDialogs();
  initializeSearchFeatures();
  initializePagination();

  // Auto-hide alerts after 5 seconds
  setTimeout(function () {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function (alert) {
      if (alert.classList.contains('alert-dismissible')) {
        const closeBtn = alert.querySelector('.btn-close');
        if (closeBtn) {
          closeBtn.click();
        }
      }
    });
  }, 5000);
});

/**
 * Initialize image upload functionality
 */
function initializeImageUpload() {
  const fileInput = document.getElementById('image');
  if (!fileInput) return;

  // Create drag and drop functionality
  createDragDropArea(fileInput);

  // Handle file selection
  fileInput.addEventListener('change', function (e) {
    handleFileSelection(e.target.files[0]);
  });
}

/**
 * Create drag and drop area for file upload
 */
function createDragDropArea(fileInput) {
  const dropZone = document.createElement('div');
  dropZone.className = 'file-drop-zone';
  dropZone.innerHTML = `
        <i class="fas fa-cloud-upload-alt"></i>
        <p><strong>Click to select</strong> or drag and drop an image here</p>
        <small class="text-muted">JPG, JPEG, PNG, GIF up to 5MB</small>
    `;

  // Insert drop zone after file input
  fileInput.parentNode.insertBefore(dropZone, fileInput.nextSibling);
  fileInput.style.display = 'none';

  // Click to open file dialog
  dropZone.addEventListener('click', function () {
    fileInput.click();
  });

  // Prevent default drag behaviors
  ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
    dropZone.addEventListener(eventName, preventDefaults, false);
    document.body.addEventListener(eventName, preventDefaults, false);
  });

  // Highlight drop zone when item is dragged over it
  ['dragenter', 'dragover'].forEach(eventName => {
    dropZone.addEventListener(eventName, function () {
      dropZone.classList.add('dragover');
    }, false);
  });

  ['dragleave', 'drop'].forEach(eventName => {
    dropZone.addEventListener(eventName, function () {
      dropZone.classList.remove('dragover');
    }, false);
  });

  // Handle dropped files
  dropZone.addEventListener('drop', function (e) {
    const files = e.dataTransfer.files;
    if (files.length > 0) {
      fileInput.files = files;
      handleFileSelection(files[0]);
    }
  }, false);
}

/**
 * Prevent default drag behaviors
 */
function preventDefaults(e) {
  e.preventDefault();
  e.stopPropagation();
}

/**
 * Handle file selection and validation
 */
function handleFileSelection(file) {
  if (!file) return;

  // Validate file type
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
  if (!allowedTypes.includes(file.type)) {
    showAlert('Please select a valid image file (JPG, JPEG, PNG, or GIF).', 'danger');
    return;
  }

  // Validate file size (5MB max)
  const maxSize = 5 * 1024 * 1024; // 5MB
  if (file.size > maxSize) {
    showAlert('File size must be less than 5MB.', 'danger');
    return;
  }

  // Show preview
  previewImage(file);
}

/**
 * Preview selected image
 */
function previewImage(file) {
  const reader = new FileReader();

  reader.onload = function (e) {
    const previewContainer = document.getElementById('imagePreview');
    const previewImg = document.getElementById('preview');

    if (previewContainer && previewImg) {
      previewImg.src = e.target.result;
      previewContainer.style.display = 'block';
    }
  };

  reader.readAsDataURL(file);
}

/**
 * Remove image preview
 */
function removeImagePreview() {
  const fileInput = document.getElementById('image');
  const previewContainer = document.getElementById('imagePreview');
  const previewImg = document.getElementById('preview');

  if (fileInput) fileInput.value = '';
  if (previewContainer) previewContainer.style.display = 'none';
  if (previewImg) previewImg.src = '';
}

/**
 * Initialize form validation
 */
function initializeFormValidation() {
  const form = document.getElementById('categoryForm');
  if (!form) return;

  form.addEventListener('submit', function (e) {
    if (!validateForm()) {
      e.preventDefault();
    }
  });

  // Real-time validation
  const nameInput = document.getElementById('name');
  const descriptionInput = document.getElementById('description');

  if (nameInput) {
    nameInput.addEventListener('input', function () {
      validateField(this, 'Category name is required', 100);
    });
  }

  if (descriptionInput) {
    descriptionInput.addEventListener('input', function () {
      validateField(this, '', 500);
    });
  }
}

/**
 * Validate form fields
 */
function validateForm() {
  let isValid = true;

  // Validate name
  const nameInput = document.getElementById('name');
  if (nameInput) {
    if (!validateField(nameInput, 'Category name is required', 100)) {
      isValid = false;
    }
  }

  // Validate description
  const descriptionInput = document.getElementById('description');
  if (descriptionInput) {
    if (!validateField(descriptionInput, '', 500)) {
      isValid = false;
    }
  }

  return isValid;
}

/**
 * Validate individual field
 */
function validateField(field, requiredMessage, maxLength) {
  const value = field.value.trim();
  let isValid = true;
  let message = '';

  // Required validation
  if (requiredMessage && value === '') {
    isValid = false;
    message = requiredMessage;
  }

  // Max length validation
  if (value.length > maxLength) {
    isValid = false;
    message = `Maximum ${maxLength} characters allowed`;
  }

  // Update field styling
  if (isValid) {
    field.classList.remove('is-invalid');
    field.classList.add('is-valid');
  } else {
    field.classList.remove('is-valid');
    field.classList.add('is-invalid');
  }

  // Show/hide validation message
  let feedback = field.parentNode.querySelector('.invalid-feedback');
  if (!feedback && !isValid) {
    feedback = document.createElement('div');
    feedback.className = 'invalid-feedback';
    field.parentNode.appendChild(feedback);
  }

  if (feedback) {
    feedback.textContent = message;
    feedback.style.display = isValid ? 'none' : 'block';
  }

  return isValid;
}

/**
 * Initialize confirmation dialogs
 */
function initializeConfirmDialogs() {
  // Delete confirmations
  const deleteLinks = document.querySelectorAll('a[href*="/delete"]');
  deleteLinks.forEach(function (link) {
    link.addEventListener('click', function (e) {
      if (!confirm('Are you sure you want to delete this category? This action cannot be undone.')) {
        e.preventDefault();
      }
    });
  });

  // Status toggle confirmations
  const toggleLinks = document.querySelectorAll('a[href*="/toggle"]');
  toggleLinks.forEach(function (link) {
    link.addEventListener('click', function (e) {
      if (!confirm('Are you sure you want to change the status of this category?')) {
        e.preventDefault();
      }
    });
  });
}

/**
 * Initialize search features
 */
function initializeSearchFeatures() {
  const searchForm = document.querySelector('form[action*="/search"]');
  if (!searchForm) return;

  const searchInput = searchForm.querySelector('input[name="keyword"]');
  if (!searchInput) return;

  // Auto-submit search after typing delay
  let searchTimeout;
  searchInput.addEventListener('input', function () {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(function () {
      if (searchInput.value.trim().length >= 2 || searchInput.value.trim().length === 0) {
        searchForm.submit();
      }
    }, 500);
  });

  // Clear search
  const clearBtn = searchForm.querySelector('.btn-outline-danger');
  if (clearBtn) {
    clearBtn.addEventListener('click', function (e) {
      e.preventDefault();
      searchInput.value = '';
      window.location.href = clearBtn.href;
    });
  }
}

/**
 * Initialize pagination
 */
function initializePagination() {
  const paginationLinks = document.querySelectorAll('.pagination .page-link');

  paginationLinks.forEach(function (link) {
    link.addEventListener('click', function (e) {
      // Add loading state
      const text = link.textContent;
      link.innerHTML = '<span class="loading-spinner"></span>';

      // Restore text after a delay (in case of slow navigation)
      setTimeout(function () {
        link.textContent = text;
      }, 2000);
    });
  });
}

/**
 * Show alert message
 */
function showAlert(message, type = 'info') {
  const alertContainer = document.createElement('div');
  alertContainer.className = `alert alert-${type} alert-dismissible fade show`;
  alertContainer.innerHTML = `
        <i class="fas fa-${type === 'danger' ? 'exclamation-circle' : 'info-circle'}"></i>
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

  // Insert at the top of the container
  const container = document.querySelector('.container');
  if (container) {
    container.insertBefore(alertContainer, container.firstChild);

    // Auto-hide after 5 seconds
    setTimeout(function () {
      const closeBtn = alertContainer.querySelector('.btn-close');
      if (closeBtn) {
        closeBtn.click();
      }
    }, 5000);
  }
}

/**
 * Utility function to format file size
 */
function formatFileSize(bytes) {
  if (bytes === 0) return '0 Bytes';

  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

/**
 * Utility function to get file extension
 */
function getFileExtension(filename) {
  return filename.slice((filename.lastIndexOf('.') - 1 >>> 0) + 2);
}

/**
 * Add loading state to buttons
 */
function addButtonLoading(button, text = 'Loading...') {
  button.disabled = true;
  button.dataset.originalText = button.innerHTML;
  button.innerHTML = `<span class="loading-spinner"></span> ${text}`;
}

/**
 * Remove loading state from buttons
 */
function removeButtonLoading(button) {
  button.disabled = false;
  if (button.dataset.originalText) {
    button.innerHTML = button.dataset.originalText;
    delete button.dataset.originalText;
  }
}