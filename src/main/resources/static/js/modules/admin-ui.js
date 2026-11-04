/**
 * Modulo UI para el Panel de Administracion
 * Encargado de formatear y dibujar las tablas de Solicitudes, Clientes, Reglas de IP, Tokens y Usuarios.
 */

export function renderAdminHeader(adminIp, cooldownMinutes) {
    $('#lblAdminIp').text(adminIp || 'Detectando...');
    if (cooldownMinutes) {
        $('#txtCooldownMinutes').val(cooldownMinutes);
    }
}

export function renderRequestsTable(requests) {
    const $tbody = $('#tblRequestsBody');
    $tbody.empty();

    if (!requests || requests.length === 0) {
        $tbody.html('<tr><td colspan="6" class="text-center text-secondary py-3">No hay solicitudes registradas.</td></tr>');
        return;
    }

    requests.forEach(function (r) {
        let statusBadge = '<span class="badge text-bg-warning">PENDIENTE</span>';
        if (r.status === 'APPROVED') {
            const dur = r.accessDurationMinutes ? ' (' + r.accessDurationMinutes + 'm)' : ' (Permanente)';
            statusBadge = '<span class="badge text-bg-success">APROBADO' + dur + '</span>';
        } else if (r.status === 'REJECTED') {
            statusBadge = '<span class="badge text-bg-danger">RECHAZADO</span>';
        }

        let actionButtons = '';
        if (r.status === 'PENDING') {
            actionButtons = '<button class="btn btn-sm btn-outline-warning btn-open-respond" ' +
                'data-id="' + r.id + '" ' +
                'data-user="' + escapeHtml(r.requestedBy) + '" ' +
                'data-ip="' + r.ipAddress + '" ' +
                'data-reason="' + escapeHtml(r.justification) + '">' +
                '<i class="bi bi-pencil-square me-1"></i>Responder</button>';
        } else {
            actionButtons = '<span class="text-secondary small">Procesada</span>';
        }

        const dateStr = r.createdAt ? r.createdAt.substring(0, 19).replace('T', ' ') : '-';
        const row = '<tr>' +
            '<td class="small text-secondary">' + dateStr + '</td>' +
            '<td><code class="text-info">' + escapeHtml(r.ipAddress) + '</code></td>' +
            '<td class="fw-semibold">' + escapeHtml(r.requestedBy) + '</td>' +
            '<td class="small">' + escapeHtml(r.justification) + '</td>' +
            '<td>' + statusBadge + '</td>' +
            '<td class="text-end">' + actionButtons + '</td>' +
            '</tr>';
        $tbody.append(row);
    });
}

export function renderConnectedClientsTable(clients) {
    const $tbody = $('#tblClientsBody');
    $tbody.empty();
    const list = clients || [];
    $('#badgeClientsCount').text(list.length + ' IPs');

    if (list.length === 0) {
        $tbody.html('<tr><td colspan="5" class="text-center text-secondary py-3">Sin actividad de IPs registrada.</td></tr>');
        return;
    }

    list.forEach(function (c) {
        const time = c.lastSeen ? c.lastSeen.substring(11, 19) : '-';
        const statusBadge = c.allowed
            ? '<span class="badge text-bg-success me-1">Permitido</span>'
            : '<span class="badge text-bg-danger me-1">Bloqueado</span>';

        const quickAction = '<button class="btn btn-sm btn-outline-danger btn-block-ip py-0" data-ip="' + c.ipAddress + '"><i class="bi bi-slash-circle me-1"></i>Bloquear</button> ' +
            '<button class="btn btn-sm btn-outline-success btn-grant-ip-quick py-0" data-ip="' + c.ipAddress + '"><i class="bi bi-check me-1"></i>Dar 1 Día</button>';

        const row = '<tr>' +
            '<td><code>' + escapeHtml(c.ipAddress) + '</code> ' + statusBadge + '</td>' +
            '<td class="small">' + escapeHtml(c.username) + '</td>' +
            '<td class="small text-secondary"><code>' + escapeHtml(c.lastPath) + '</code></td>' +
            '<td class="small">' + time + '</td>' +
            '<td class="text-end">' + quickAction + '</td>' +
            '</tr>';
        $tbody.append(row);
    });
}

export function renderGrantsTable(grants) {
    const $tbody = $('#tblGrantsBody');
    $tbody.empty();
    const list = grants || [];

    if (list.length === 0) {
        $tbody.html('<tr><td colspan="5" class="text-center text-secondary py-3">No hay reglas dinámicas de IP activas.</td></tr>');
        return;
    }

    list.forEach(function (g) {
        const state = g.blocked
            ? '<span class="badge text-bg-danger">BLOQUEADA</span>'
            : '<span class="badge text-bg-success">AUTORIZADA</span>';

        const exp = g.expiresAt
            ? g.expiresAt.substring(0, 19).replace('T', ' ')
            : '<span class="text-info">Permanente</span>';

        const actionBtn = '<button class="btn btn-sm btn-outline-secondary btn-unblock-ip py-0" data-ip="' + g.ipAddress + '"><i class="bi bi-trash me-1"></i>Quitar regla</button>';

        const row = '<tr>' +
            '<td><code>' + escapeHtml(g.ipAddress) + '</code></td>' +
            '<td>' + state + '</td>' +
            '<td class="small">' + exp + '</td>' +
            '<td class="small">' + escapeHtml(g.reason || '-') + '</td>' +
            '<td class="text-end">' + actionBtn + '</td>' +
            '</tr>';
        $tbody.append(row);
    });
}

/**
 * Renderiza la tabla de tokens JWT activos asegurando visibilidad de subject, expiracion, preview y boton revocar.
 */
export function renderTokensTable(tokens) {
    const $tbody = $('#tblTokensBody');
    $tbody.empty();
    const list = tokens || [];
    $('#badgeTokensCount').text(list.length + ' Tokens');

    if (list.length === 0) {
        $tbody.html('<tr><td colspan="5" class="text-center text-secondary py-3">No hay tokens JWT activos en este momento.</td></tr>');
        return;
    }

    list.forEach(function (t) {
        // t puede ser AdminTokenViewDto o AuthToken normal
        const username = t.username || t.subject || 'Desconocido';
        const roles = (t.roles || []).join(', ') || 'ROLE_USER';
        const exp = t.expiresAtFormatted || (t.expiresAt ? t.expiresAt.substring(11, 19) : '-');
        const tokenVal = t.token || '';
        const preview = t.preview || (tokenVal.length > 22 ? tokenVal.substring(0, 22) + '...' : tokenVal);

        const row = '<tr>' +
            '<td class="fw-semibold text-info">' + escapeHtml(username) + '</td>' +
            '<td class="small"><span class="badge text-bg-secondary">' + escapeHtml(roles) + '</span></td>' +
            '<td class="small">' + escapeHtml(exp) + '</td>' +
            '<td class="token-cell" title="' + escapeHtml(tokenVal) + '">' + escapeHtml(preview) + '</td>' +
            '<td class="text-end">' +
            '<button class="btn btn-sm btn-outline-danger btn-revoke-token py-0" data-token="' + escapeHtml(tokenVal) + '"><i class="bi bi-x-octagon me-1"></i>Revocar</button>' +
            '</td>' +
            '</tr>';
        $tbody.append(row);
    });
}

export function renderUsersList(users) {
    const $list = $('#listUsers');
    $list.empty();
    const list = users || [];

    if (list.length === 0) {
        $list.html('<li class="list-group-item bg-transparent text-secondary">Sin usuarios.</li>');
        return;
    }

    list.forEach(function (u) {
        const roles = (u.roles || []).join(', ') || 'ROLE_USER';
        const item = '<li class="list-group-item bg-transparent text-light d-flex justify-content-between align-items-center px-0">' +
            '<div><b class="text-info">' + escapeHtml(u.username) + '</b> <span class="text-secondary small">(' + escapeHtml(roles) + ')</span></div>' +
            '<button class="btn btn-sm btn-outline-danger btn-revoke-user-tokens py-0" data-user="' + escapeHtml(u.username) + '" title="Revocar todos sus tokens JWT"><i class="bi bi-shield-slash"></i> Revocar JWTs</button>' +
            '</li>';
        $list.append(item);
    });
}

export function escapeHtml(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
