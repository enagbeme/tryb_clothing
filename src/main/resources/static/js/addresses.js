document.addEventListener('DOMContentLoaded', function() {
    const addAddressBtn = document.getElementById('addAddressBtn');
    const cancelAddressBtn = document.getElementById('cancelAddressBtn');
    const addressFormContainer = document.getElementById('addressFormContainer');

    // Show address form
    if (addAddressBtn) {
        addAddressBtn.addEventListener('click', function() {
            addressFormContainer.style.display = 'block';
            addAddressBtn.style.display = 'none';
            // Reset form
            const form = addressFormContainer.querySelector('form');
            if (form) form.reset();
        });
    }

    // Hide address form
    if (cancelAddressBtn) {
        cancelAddressBtn.addEventListener('click', function() {
            addressFormContainer.style.display = 'none';
            addAddressBtn.style.display = 'block';
        });
    }

    // Handle set default address
    const setDefaultButtons = document.querySelectorAll('form[action*="set-default"]');
    setDefaultButtons.forEach(form => {
        form.addEventListener('submit', async function(e) {
            e.preventDefault();
            try {
                const response = await fetch(form.action, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    }
                });

                if (response.ok) {
                    window.location.reload();
                } else {
                    throw new Error('Failed to set default address');
                }
            } catch (error) {
                console.error('Error:', error);
                alert('Failed to set default address. Please try again.');
            }
        });
    });

    // Handle delete address confirmation
    const deleteButtons = document.querySelectorAll('form[action*="delete"] button');
    deleteButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            if (!confirm('Are you sure you want to delete this address?')) {
                e.preventDefault();
            }
        });
    });
});