// Navigation
document.addEventListener('DOMContentLoaded', function() {
    const navItems = document.querySelectorAll('.sidebar nav ul li');
    const pages = document.querySelectorAll('.page');

    navItems.forEach(item => {
        item.addEventListener('click', function() {
            // Remove active class from all items
            navItems.forEach(nav => nav.classList.remove('active'));
            // Add active class to clicked item
            this.classList.add('active');

            // Hide all pages
            pages.forEach(page => page.classList.remove('active'));
            // Show selected page
            const pageId = this.getAttribute('data-page') + '-page';
            document.getElementById(pageId).classList.add('active');
        });
    });
});

// Correction System
let currentWord = null;
let suggestionsContainer = null;

document.addEventListener('DOMContentLoaded', function() {
    const correctionText = document.getElementById('correction-text');
    suggestionsContainer = document.getElementById('suggestions-container');

    correctionText.addEventListener('input', debounce(handleTextInput, 300));
    correctionText.addEventListener('keydown', handleKeyDown);
    document.addEventListener('click', handleDocumentClick);
});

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

async function handleTextInput(event) {
    const text = event.target.textContent;
    const words = text.split(/\s+/);
    const lastWord = words[words.length - 1];
    
    if (lastWord.length > 2) {
        try {
            const response = await fetch('/api/correct', {
                method: 'POST',
                body: lastWord
            });
            const result = await response.json();
            
            if (result && Object.keys(result).length > 0) {
                showSuggestions(result[lastWord], event.target);
                currentWord = lastWord;
            } else {
                hideSuggestions();
            }
        } catch (error) {
            console.error('Error:', error);
        }
    } else {
        hideSuggestions();
    }
}

function showSuggestions(suggestions, targetElement) {
    if (!suggestions || suggestions.length === 0) {
        hideSuggestions();
        return;
    }

    const selection = window.getSelection();
    const range = selection.getRangeAt(0);
    const rect = range.getBoundingClientRect();

    suggestionsContainer.innerHTML = '';
    suggestions.forEach(suggestion => {
        const div = document.createElement('div');
        div.className = 'suggestion-item';
        div.textContent = suggestion;
        div.onclick = () => replaceWord(suggestion);
        suggestionsContainer.appendChild(div);
    });

    suggestionsContainer.style.top = `${rect.bottom + window.scrollY + 5}px`;
    suggestionsContainer.style.left = `${rect.left + window.scrollX}px`;
    suggestionsContainer.classList.add('active');
}

function hideSuggestions() {
    suggestionsContainer.classList.remove('active');
    currentWord = null;
}

function replaceWord(suggestion) {
    const correctionText = document.getElementById('correction-text');
    const text = correctionText.textContent;
    const words = text.split(/\s+/);
    words[words.length - 1] = suggestion;
    correctionText.textContent = words.join(' ');
    hideSuggestions();
}

function handleKeyDown(event) {
    if (event.key === 'Escape') {
        hideSuggestions();
    }
}

function handleDocumentClick(event) {
    if (!event.target.closest('#correction-text') && !event.target.closest('#suggestions-container')) {
        hideSuggestions();
    }
}

async function segmentText() {
    const text = document.getElementById('segmentation-text').value;
    if (!text) return;

    try {
        const response = await fetch('/api/segment', {
            method: 'POST',
            body: text
        });
        const result = await response.json();
        displayResult('segmentation-result', result);
    } catch (error) {
        console.error('Error:', error);
        displayError('segmentation-result', 'Erreur lors de la segmentation');
    }
}

// Helper functions
function displayResult(elementId, result) {
    const element = document.getElementById(elementId);
    
    switch(elementId) {
        case 'correction-result':
            displayCorrectionResult(element, result);
            break;
        case 'segmentation-result':
            displaySegmentationResult(element, result);
            break;
        default:
            element.innerHTML = JSON.stringify(result, null, 2);
    }
}

function displayCorrectionResult(element, result) {
    if (!result || Object.keys(result).length === 0) {
        element.innerHTML = '<div class="no-result">Aucune correction nécessaire</div>';
        return;
    }

    let html = '<div class="corrections-container">';
    for (const [word, suggestions] of Object.entries(result)) {
        html += `<div class="correction-item">
            <div class="word">
                <i class="fas fa-pencil-alt"></i>
                <span>${word}</span>
            </div>`;
        
        if (suggestions && suggestions.length > 0) {
            html += '<div class="suggestions">';
            suggestions.forEach(suggestion => {
                html += `<span class="suggestion">${suggestion}</span>`;
            });
            html += '</div>';
        }
        html += '</div>';
    }
    html += '</div>';
    element.innerHTML = html;
}

function displaySegmentationResult(element, result) {
    if (!result || result.length === 0) {
        element.innerHTML = '<div class="no-result">Aucun segment trouvé</div>';
        return;
    }

    let html = '<div class="segments-container">';
    result.forEach((cluster, index) => {
        html += `<div class="segment-group">
            <div class="segment-header">
                <i class="fas fa-layer-group"></i>
                <span>Groupe ${index + 1}</span>
            </div>
            <div class="segment-content">`;
        
        cluster.forEach(text => {
            html += `<div class="segment-item">${text}</div>`;
        });
        
        html += '</div></div>';
    });
    html += '</div>';
    element.innerHTML = html;
}

function displayError(elementId, message) {
    const element = document.getElementById(elementId);
    element.innerHTML = `
        <div class="error-message">
            <i class="fas fa-exclamation-triangle"></i>
            <span>${message}</span>
        </div>`;
}
