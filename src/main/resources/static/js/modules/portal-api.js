/**
 * Modulo API para el Portal de Usuario Normal
 * Centraliza las llamadas AJAX hacia los endpoints publicos, de saludo y login.
 */

export function fetchConfigInfo() {
    return $.ajax({
        url: '/api/public/config-info',
        method: 'GET'
    });
}

export function sendGreeting(text, token) {
    const headers = {};
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    return $.ajax({
        url: '/api/greeting?text=' + encodeURIComponent(text || ''),
        method: 'GET',
        headers: headers
    });
}

export function submitAccessRequest(requestedBy, justification) {
    return $.ajax({
        url: '/api/public/access-request',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            requestedBy: requestedBy,
            justification: justification
        })
    });
}

export function loginUser(username, password) {
    return $.ajax({
        url: '/api/auth/login',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            username: username,
            password: password
        })
    });
}
