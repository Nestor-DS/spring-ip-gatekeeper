/**
 * Modulo API para el Panel de Administracion
 * Centraliza las llamadas AJAX hacia /api/admin/**
 */

export function fetchAdminOverview() {
    return $.ajax({
        url: '/api/admin/overview',
        method: 'GET'
    });
}

export function grantIpAccess(ip, durationMinutes, reason) {
    return $.ajax({
        url: '/api/admin/ip/grant',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            ipAddress: ip,
            durationMinutes: durationMinutes ? parseInt(durationMinutes, 10) : null,
            reason: reason || 'Acceso manual'
        })
    });
}

export function blockIp(ip, reason) {
    return $.ajax({
        url: '/api/admin/ip/block?ip=' + encodeURIComponent(ip) + '&reason=' + encodeURIComponent(reason || 'Bloqueo manual'),
        method: 'POST'
    });
}

export function unblockIp(ip) {
    return $.ajax({
        url: '/api/admin/ip/unblock?ip=' + encodeURIComponent(ip),
        method: 'POST'
    });
}

export function approveRequest(requestId, durationMinutes) {
    const url = '/api/admin/requests/' + requestId + '/approve' + (durationMinutes ? '?durationMinutes=' + durationMinutes : '');
    return $.ajax({
        url: url,
        method: 'POST'
    });
}

export function rejectRequest(requestId, blockIpFlag) {
    return $.ajax({
        url: '/api/admin/requests/' + requestId + '/reject?block=' + Boolean(blockIpFlag),
        method: 'POST'
    });
}

export function createUser(username, password, roles) {
    return $.ajax({
        url: '/api/admin/users',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            username: username,
            password: password,
            roles: roles
        })
    });
}

export function revokeToken(token) {
    return $.ajax({
        url: '/api/admin/tokens?token=' + encodeURIComponent(token),
        method: 'DELETE'
    });
}

export function revokeUserTokens(username) {
    return $.ajax({
        url: '/api/admin/tokens/user/' + encodeURIComponent(username),
        method: 'DELETE'
    });
}

export function updateCooldown(minutes) {
    return $.ajax({
        url: '/api/admin/cooldown?minutes=' + minutes,
        method: 'POST'
    });
}
