// Main JavaScript file for TRYB Clothing

document.addEventListener('DOMContentLoaded', function() {
    // Initialize components
    initializeNavbar();
    initializeProductCards();
    initializeImageGallery();
    initializeFormValidation();
    initializeAnimations();
    initializeLazyLoading();
    initializeSmoothScroll();
    initializeHeroParallax();
});

// Smooth scrolling
function initializeSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
}

// Parallax effect for hero section
function initializeHeroParallax() {
    const heroSection = document.querySelector('.hero');
    const heroContent = document.querySelector('.hero-content');
    
    if (heroSection && heroContent) {
        window.addEventListener('scroll', () => {
            const scrolled = window.pageYOffset;
            const rate = scrolled * 0.5;
            
            heroContent.style.transform = `translate3d(0, ${rate}px, 0)`;
            heroSection.style.backgroundPositionY = `${scrolled * 0.5}px`;
        });
    }
}

// Initialize animations with Intersection Observer
function initializeAnimations() {
    const animatedElements = document.querySelectorAll('.product-card, .collection-card, .hero-content');
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-in');
                observer.unobserve(entry.target);
            }
        });
    }, {
        threshold: 0.2,
        rootMargin: '50px'
    });

    animatedElements.forEach(el => observer.observe(el));
}

// Initialize lazy loading for images
function initializeLazyLoading() {
    const images = document.querySelectorAll('img[data-src]');
    
    const imageObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.dataset.src;
                img.removeAttribute('data-src');
                imageObserver.unobserve(img);
            }
        });
    });

    images.forEach(img => imageObserver.observe(img));
}

// Navbar functionality
function initializeNavbar() {
    const mobileMenuBtn = document.querySelector('.mobile-menu-btn');
    const navLinks = document.querySelector('.nav-links');

    if (mobileMenuBtn) {
        mobileMenuBtn.addEventListener('click', () => {
            navLinks.classList.toggle('active');
        });
    }
}

// Product cards animations and interactions
function initializeProductCards() {
    const productCards = document.querySelectorAll('.product-card');

    productCards.forEach(card => {
        // Add hover effect with smooth transition
        card.addEventListener('mouseenter', () => {
            card.classList.add('hover');
            card.style.transform = 'translateY(-10px)';
            card.style.transition = 'var(--transition-smooth)';
        });

        card.addEventListener('mouseleave', () => {
            card.classList.remove('hover');
            card.style.transform = 'translateY(0)';
        });

        // Quick view functionality
        const quickViewBtn = card.querySelector('.btn-quick-view');
        if (quickViewBtn) {
            quickViewBtn.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                showQuickView(card);
            });
        }

        // Add to cart animation
        const addToCartBtn = card.querySelector('.btn-add-cart');
        if (addToCartBtn) {
            addToCartBtn.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                addToCartBtn.classList.add('added');
                setTimeout(() => {
                    addToCartBtn.classList.remove('added');
                }, 1500);
            });
        }
    });
}

// Quick view modal
function showQuickView(card) {
    const modal = document.createElement('div');
    modal.className = 'quick-view-modal';
    modal.innerHTML = `
        <div class="modal-content">
            <button class="close-modal">×</button>
            <div class="product-preview">
                <img src="${card.querySelector('img').src}" alt="Product preview">
                <div class="product-details">
                    <h3>${card.querySelector('h3').textContent}</h3>
                    <p class="price">${card.querySelector('.price').textContent}</p>
                    <button class="btn btn-primary">Add to Cart</button>
                </div>
            </div>
        </div>
    `;

    document.body.appendChild(modal);
    setTimeout(() => modal.classList.add('active'), 10);

    modal.querySelector('.close-modal').addEventListener('click', () => {
        modal.classList.remove('active');
        setTimeout(() => modal.remove(), 300);
    });
}

// Image gallery functionality
function initializeImageGallery() {
    const productImages = document.querySelectorAll('.product-image');
    
    productImages.forEach(image => {
        image.addEventListener('click', () => {
            // Create modal for image preview
            const modal = document.createElement('div');
            modal.className = 'image-modal';
            
            const modalImg = document.createElement('img');
            modalImg.src = image.src;
            modalImg.alt = image.alt;
            
            modal.appendChild(modalImg);
            document.body.appendChild(modal);
            
            // Close modal on click
            modal.addEventListener('click', () => {
                modal.remove();
            });
        });
    });
}

// Form validation
function initializeFormValidation() {
    const productForm = document.querySelector('#productForm');
    const registrationForm = document.querySelector('.auth-form');
    
    if (productForm) {
        productForm.addEventListener('submit', (e) => {
            let isValid = true;
            const requiredFields = productForm.querySelectorAll('[required]');
            
            requiredFields.forEach(field => {
                if (!field.value.trim()) {
                    isValid = false;
                    showError(field, 'This field is required');
                } else {
                    clearError(field);
                }
            });
            
            if (!isValid) {
                e.preventDefault();
            }
        });
    }

    if (registrationForm) {
        registrationForm.addEventListener('submit', (e) => {
            let isValid = true;
            const requiredFields = registrationForm.querySelectorAll('[required]');
            
            requiredFields.forEach(field => {
                if (!field.value.trim()) {
                    isValid = false;
                    showError(field, 'This field is required');
                } else if (field.type === 'email' && !isValidEmail(field.value)) {
                    isValid = false;
                    showError(field, 'Please enter a valid email address');
                } else if (field.type === 'password' && !isValidPassword(field.value)) {
                    isValid = false;
                    showError(field, 'Password must be at least 8 characters long and contain at least one letter and one number');
                } else {
                    clearError(field);
                }
            });
            
            if (!isValid) {
                e.preventDefault();
            }
        });
    }
}

// Email validation
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Password validation
function isValidPassword(password) {
    const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/;
    return passwordRegex.test(password);
}

// Error handling functions
function showError(field, message) {
    const errorDiv = field.nextElementSibling?.classList.contains('error-message') ?
        field.nextElementSibling :
        createErrorElement();
    
    errorDiv.textContent = message;
    if (!field.nextElementSibling?.classList.contains('error-message')) {
        field.parentNode.insertBefore(errorDiv, field.nextSibling);
    }
    field.classList.add('error');
}

function clearError(field) {
    const errorDiv = field.nextElementSibling;
    if (errorDiv?.classList.contains('error-message')) {
        errorDiv.remove();
    }
    field.classList.remove('error');
}

function createErrorElement() {
    const div = document.createElement('div');
    div.className = 'error-message';
    return div;
}

// Utility functions
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// Add smooth scrolling
document.querySelectorAll('a[href^="#"]').forEach(anchor => {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();
        document.querySelector(this.getAttribute('href')).scrollIntoView({
            behavior: 'smooth'
        });
    });
});