document.addEventListener('DOMContentLoaded', function() {
    const savedAddressSelect = document.getElementById('savedAddressSelect');
    const addressFields = [
        'streetAddress',
        'city',
        'state',
        'zipCode',
        'country'
    ];

    if (savedAddressSelect) {
        savedAddressSelect.addEventListener('change', function() {
            const selectedOption = this.options[this.selectedIndex];
            const addressData = selectedOption.dataset;

            if (this.value) {
                // Fetch address details
                fetch(`/addresses/${this.value}`)
                    .then(response => response.json())
                    .then(address => {
                        // Populate form fields with address data
                        document.getElementById('streetAddress').value = address.streetAddress;
                        document.getElementById('city').value = address.city;
                        document.getElementById('state').value = address.state;
                        document.getElementById('zipCode').value = address.zipCode;
                        document.getElementById('country').value = address.country;

                        // Disable address fields when using saved address
                        addressFields.forEach(field => {
                            document.getElementById(field).readOnly = true;
                        });
                    })
                    .catch(error => {
                        console.error('Error fetching address details:', error);
                    });
            } else {
                // Clear and enable form fields when "Use new address" is selected
                addressFields.forEach(field => {
                    const element = document.getElementById(field);
                    element.value = '';
                    element.readOnly = false;
                });
            }
        });
    }

    // Form validation
    const checkoutForm = document.querySelector('form');
    if (checkoutForm) {
        checkoutForm.addEventListener('submit', function(e) {
            let isValid = true;

            // Basic validation for required fields
            const requiredFields = checkoutForm.querySelectorAll('[required]');
            requiredFields.forEach(field => {
                if (!field.value.trim()) {
                    isValid = false;
                    field.classList.add('error');
                } else {
                    field.classList.remove('error');
                }
            });

            // Email validation
            const emailField = document.getElementById('email');
            if (emailField && !isValidEmail(emailField.value)) {
                isValid = false;
                emailField.classList.add('error');
            }

            if (!isValid) {
                e.preventDefault();
                alert('Please fill in all required fields correctly.');
            }
        });
    }

    // Email validation helper
    function isValidEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    // Handle create account checkbox
    const createAccountCheckbox = document.getElementById('createAccount');
    const passwordGroup = document.getElementById('passwordGroup');
    
    if (createAccountCheckbox && passwordGroup) {
        // Set initial state
        passwordGroup.style.display = createAccountCheckbox.checked ? 'block' : 'none';
        
        createAccountCheckbox.addEventListener('change', function() {
            passwordGroup.style.display = this.checked ? 'block' : 'none';
            
            // Clear password field when unchecking create account
            if (!this.checked) {
                const passwordInput = document.querySelector('input[name="password"]');
                if (passwordInput) {
                    passwordInput.value = '';
                }
            }
        });
    }
});