/**
 * Modulo UI para el Portal de Usuario Normal
 * Maneja el renderizado del DOM, ventanas previas (Gatekeeper) y pantallas de usuario.
 */

export function renderIpAndRole(ip, role, hasLoggedInUser) {
    $('#lblUserIp').text(ip);
    $('#modalIpAddress').val(ip);

    if (role === 'ADMIN') {
        $('#badgeIpRole').html('<span class="badge text-bg-warning"><i class="bi bi-shield-shaded me-1"></i>Rol: ADMIN (IP Reconocida)</span>');
        $('#viewAllowed').removeClass('d-none');
        $('#viewGatekeeper').addClass('d-none');
    } else if (role === 'USER') {
        $('#badgeIpRole').html('<span class="badge text-bg-success"><i class="bi bi-person-check me-1"></i>Rol: USER (IP Reconocida)</span>');
        $('#viewAllowed').removeClass('d-none');
        $('#viewGatekeeper').addClass('d-none');
    } else if (hasLoggedInUser) {
        // IP no autorizada por sí sola, pero ya inició sesión mediante Login (JWT)
        $('#badgeIpRole').html('<span class="badge text-bg-info"><i class="bi bi-person-badge-fill me-1"></i>Sesión Iniciada por Login</span>');
        $('#viewAllowed').removeClass('d-none');
        $('#viewGatekeeper').addClass('d-none');
        $('#btnLogout').removeClass('d-none');
    } else {
        // IP NO RECONOCIDA -> Mostrar ventana previa (Gatekeeper)
        $('#badgeIpRole').html('<span class="badge text-bg-danger"><i class="bi bi-x-circle me-1"></i>Usuario no reconocido</span>');
        $('#viewAllowed').addClass('d-none');
        $('#viewGatekeeper').removeClass('d-none');
        $('#btnLogout').addClass('d-none');
    }
}

export function renderGreetingSuccess(greeting, clientIp, role, authUser, remaining, limit) {
    if (remaining !== null && limit !== null) {
        $('#lblRemainingRateLimit').text(remaining + ' / ' + limit);
    }

    const userLabel = authUser ? ' &bull; Usuario: <b class="text-warning">' + escapeHtml(authUser) + '</b>' : '';

    $('#greetingResultBox').html(
        '<div class="text-info fs-2 fw-bold mb-1">' + escapeHtml(greeting) + '</div>' +
        '<div class="small text-secondary">IP: <code>' + escapeHtml(clientIp) + '</code> &bull; Rol identificado: <b class="text-light">' + escapeHtml(role) + '</b>' + userLabel + '</div>'
    );
}

export function renderGreetingError(errorObj, remaining, limit) {
    if (remaining !== null && limit !== null) {
        $('#lblRemainingRateLimit').text(remaining + ' / ' + limit);
    }

    if (errorObj.status === 429) {
        $('#greetingResultBox').html(
            '<div class="text-warning fw-bold"><i class="bi bi-exclamation-triangle-fill me-1"></i>Demasiadas Peticiones (Rate Limit)</div>' +
            '<div class="small text-secondary">' + escapeHtml(errorObj.message) + '</div>'
        );
    } else {
        $('#greetingResultBox').html('<div class="text-danger">' + escapeHtml(errorObj.message || 'Error en la petición') + '</div>');
    }
}

export function updateRateLimitIndicator(capacity) {
    if (capacity !== undefined) {
        $('#lblRemainingRateLimit').text(capacity + ' / ' + capacity);
    }
}

export function showCooldownAlert(message) {
    $('#alertRequestCooldown')
        .removeClass('d-none')
        .text(message || 'No se pudo enviar la solicitud.');
}

export function hideCooldownAlert() {
    $('#alertRequestCooldown').addClass('d-none');
}

export function showLoginError(message) {
    $('#alertLoginError')
        .removeClass('d-none')
        .text(message || 'Credenciales inválidas.');
}

export function hideLoginError() {
    $('#alertLoginError').addClass('d-none');
}

export function escapeHtml(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
