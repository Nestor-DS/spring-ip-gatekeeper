/**
 * Punto de entrada principal (ES Module) para el Panel de Administracion.
 * Importa funciones especificas desde admin-api.js y admin-ui.js.
 */

import {
    fetchAdminOverview,
    grantIpAccess,
    blockIp,
    unblockIp,
    approveRequest,
    rejectRequest,
    createUser,
    revokeToken,
    revokeUserTokens,
    updateCooldown
} from './modules/admin-api.js';

import {
    renderAdminHeader,
    renderRequestsTable,
    renderConnectedClientsTable,
    renderGrantsTable,
    renderTokensTable,
    renderUsersList
} from './modules/admin-ui.js';

export function initializeAdmin() {
    loadOverview();
    setupAdminEvents();
    // Auto-refresco cada 15 segundos
    setInterval(loadOverview, 15000);
}

function loadOverview() {
    fetchAdminOverview()
        .done(function (data) {
            renderAdminHeader(data.adminIp, data.cooldownMinutes);
            renderRequestsTable(data.accessRequests);
            renderConnectedClientsTable(data.connectedClients);
            renderGrantsTable(data.dynamicGrants);
            renderTokensTable(data.activeTokens);
            renderUsersList(data.users);
        })
        .fail(function (xhr) {
            if (xhr.status === 403) {
                alert('ACCESO DENEGADO AL ÁREA DE ADMIN: Tu IP no está en security.admin.allowed-ips.');
                window.location.href = '/';
            }
        });
}

function setupAdminEvents() {
    // 1. Refrescar manualmente
    $('#btnRefreshAll').on('click', loadOverview);

    // 2. Cooldown
    $('#btnSaveCooldown').on('click', function () {
        const minutes = parseInt($('#txtCooldownMinutes').val(), 10);
        if (isNaN(minutes) || minutes < 1) {
            alert('Introduce un número de minutos válido');
            return;
        }
        updateCooldown(minutes)
            .done(function (res) {
                alert(res.message);
                loadOverview();
            });
    });

    // 3. Responder solicitudes (Modal)
    $(document).on('click', '.btn-open-respond', function () {
        const id = $(this).data('id');
        const user = $(this).data('user');
        const ip = $(this).data('ip');
        const reason = $(this).data('reason');

        $('#hiddenRequestId').val(id);
        $('#respReqUser').text(user);
        $('#respReqIp').text(ip);
        $('#respReqReason').text(reason);

        $('#modalRespondRequest').modal('show');
    });

    $('#btnApproveRequest').on('click', function () {
        const id = $('#hiddenRequestId').val();
        const duration = $('#selRequestDuration').val();

        approveRequest(id, duration)
            .done(function () {
                $('#modalRespondRequest').modal('hide');
                loadOverview();
            });
    });

    $('#btnRejectOnly').on('click', function () {
        const id = $('#hiddenRequestId').val();
        rejectRequest(id, false)
            .done(function () {
                $('#modalRespondRequest').modal('hide');
                loadOverview();
            });
    });

    $('#btnRejectAndBlock').on('click', function () {
        const id = $('#hiddenRequestId').val();
        rejectRequest(id, true)
            .done(function () {
                $('#modalRespondRequest').modal('hide');
                loadOverview();
            });
    });

    // 4. Bloquear / Desbloquear IPs
    $(document).on('click', '.btn-block-ip', function () {
        const ip = $(this).data('ip');
        if (confirm('¿Bloquear la IP ' + ip + '?')) {
            blockIp(ip, 'Bloqueo rápido desde consola')
                .done(loadOverview);
        }
    });

    $(document).on('click', '.btn-grant-ip-quick', function () {
        const ip = $(this).data('ip');
        grantIpAccess(ip, 1440, 'Acceso rápido concedido 1 Día')
            .done(loadOverview);
    });

    $(document).on('click', '.btn-unblock-ip', function () {
        const ip = $(this).data('ip');
        unblockIp(ip)
            .done(loadOverview);
    });

    // 5. Concesión o Bloqueo manual (Modal)
    $('#btnActionGrantManual').on('click', function () {
        const ip = $('#txtManualIp').val().trim();
        const dur = $('#selManualDuration').val();
        const reason = $('#txtManualReason').val().trim();

        if (!ip) {
            alert('Por favor introduce una dirección IP');
            return;
        }

        grantIpAccess(ip, dur, reason)
            .done(function () {
                $('#modalManualGrant').modal('hide');
                $('#txtManualIp').val('');
                loadOverview();
            });
    });

    $('#btnActionBlockManual').on('click', function () {
        const ip = $('#txtManualIp').val().trim();
        const reason = $('#txtManualReason').val().trim();

        if (!ip) {
            alert('Por favor introduce una dirección IP');
            return;
        }

        blockIp(ip, reason)
            .done(function () {
                $('#modalManualGrant').modal('hide');
                $('#txtManualIp').val('');
                loadOverview();
            });
    });

    // 6. Revocación de Tokens JWT
    $(document).on('click', '.btn-revoke-token', function () {
        const token = $(this).data('token');
        if (confirm('¿Revocar este token JWT?')) {
            revokeToken(token)
                .done(loadOverview);
        }
    });

    $(document).on('click', '.btn-revoke-user-tokens', function () {
        const user = $(this).data('user');
        if (confirm('¿Revocar todos los tokens JWT emitidos para "' + user + '"?')) {
            revokeUserTokens(user)
                .done(loadOverview);
        }
    });

    // 7. Crear nuevo usuario
    $('#formCreateUser').on('submit', function (e) {
        e.preventDefault();
        const username = $('#txtNewUsername').val().trim();
        const password = $('#txtNewPassword').val();
        const role = $('#selNewRole').val();

        createUser(username, password, [role])
            .done(function (res) {
                alert(res.message);
                $('#formCreateUser')[0].reset();
                loadOverview();
            })
            .fail(function (xhr) {
                const err = xhr.responseJSON || {};
                alert('Error: ' + (err.message || 'No se pudo crear el usuario'));
            });
    });
}

// Iniciar al cargar el DOM con jQuery
$(function () {
    initializeAdmin();
});
