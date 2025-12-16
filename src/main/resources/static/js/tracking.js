document.addEventListener('DOMContentLoaded', function() {
    // Animate the status timeline on page load
    const statusSteps = document.querySelectorAll('.status-step');
    let delay = 200;

    statusSteps.forEach((step, index) => {
        if (step.classList.contains('completed')) {
            setTimeout(() => {
                step.classList.add('animate');
                
                // Animate the line connecting to the next step
                if (index < statusSteps.length - 1) {
                    const nextStep = statusSteps[index + 1];
                    const line = document.createElement('div');
                    line.className = 'connecting-line';
                    step.appendChild(line);
                    
                    setTimeout(() => {
                        line.classList.add('animate');
                    }, 100);
                }
            }, delay);
            delay += 500;
        }
    });

    // Handle status updates if needed
    function updateOrderStatus(status) {
        const steps = {
            'PENDING': 0,
            'PROCESSING': 1,
            'SHIPPED': 2,
            'DELIVERED': 3
        };

        const currentStep = steps[status];
        if (currentStep !== undefined) {
            statusSteps.forEach((step, index) => {
                if (index <= currentStep) {
                    step.classList.add('completed');
                } else {
                    step.classList.remove('completed');
                }
            });
        }
    }

    // Auto-refresh tracking information every 5 minutes
    function refreshTrackingInfo() {
        const orderNumber = document.querySelector('[data-order-number]')?.dataset.orderNumber;
        if (orderNumber) {
            fetch(`/api/orders/${orderNumber}/status`)
                .then(response => response.json())
                .then(data => {
                    if (data.status) {
                        updateOrderStatus(data.status);
                    }
                })
                .catch(error => console.error('Error fetching order status:', error));
        }
    }

    // Set up auto-refresh
    const REFRESH_INTERVAL = 5 * 60 * 1000; // 5 minutes
    setInterval(refreshTrackingInfo, REFRESH_INTERVAL);

    // Handle cancelled orders
    const cancelledNotice = document.querySelector('.cancelled-notice');
    if (cancelledNotice) {
        statusSteps.forEach(step => {
            step.classList.add('cancelled');
        });
    }
});