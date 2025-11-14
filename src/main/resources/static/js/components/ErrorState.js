export default class ErrorState {
    static render(message, type = 'error') {
        return `
            <div class="error-state">
                <div class="error-icon">
                    <span style="font-size: 3em;">⚠️</span>
                </div>
                <div class="error-message">
                    <h5>Failed to load ${type}</h5>
                    <p>${message}</p>
                    <button class="btn btn-cosmic-outline btn-sm mt-3" onclick="window.location.reload()">
                        🔄 Try Again
                    </button>
                </div>
            </div>
        `;
    }
} 