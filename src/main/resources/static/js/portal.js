/**
 * Punto de entrada principal (ES Module) para el Portal de Usuario Normal.
 * Soporta acceso directo por IP reconocida, o ventana previa con opciones:
 * 1. Pedir acceso al admin.
 * 2. Entrar por login (JWT).
 */

import { fetchConfigInfo, sendGreeting, submitAccessRequest, loginUser } from './modules/portal-api.js';
import {
    renderIpAndRole,
    renderGreetingSuccess,
    renderGreetingError,
    updateRateLimitIndicator,
    showCooldownAlert,
    hideCooldownAlert,
    showLoginError,
    hideLoginError
} from './modules/portal-ui.js';

let currentJwtToken = sessionStorage.getItem('groogy_user_jwt') || '';
let currentUser = sessionStorage.getItem('groogy_user_name') || '';

export function initializePortal() {
    loadAccessState();
    setupEventHandlers();
}

function loadAccessState() {
    fetchConfigInfo()
        .done(function (data) {
            const hasLoggedInUser = Boolean(currentJwtToken);
            renderIpAndRole(data.detectedClientIp, data.role, hasLoggedInUser);
            if (data.rateLimit) {
                updateRateLimitIndicator(data.rateLimit.capacity);
            }
        })
        .fail(function () {
            $('#lblUserIp').text('Error de conexión');
            $('#badgeIpRole').html('<span class="badge text-bg-secondary">Desconectado</span>');
        });
}

function setupEventHandlers() {
    // 1. Enviar texto al controller -> "Hola ${texto}"
    $('#formGreeting').on('submit', function (e) {
        e.preventDefault();
        const text = $('#txtMessage').val().trim();

        sendGreeting(text, currentJwtToken)
            .done(function (data, statusText, xhr) {
                const limit = xhr.getResponseHeader('X-Rate-Limit-Limit');
                const rem = xhr.getResponseHeader('X-Rate-Limit-Remaining');
                renderGreetingSuccess(data.greeting, data.clientIp, data.role, data.authenticatedUser, rem, limit);
            })
            .fail(function (xhr) {
                const err = xhr.responseJSON || {};
                const limit = xhr.getResponseHeader('X-Rate-Limit-Limit');
                const rem = xhr.getResponseHeader('X-Rate-Limit-Remaining');

                if (xhr.status === 403 && err.error === 'IP_NOT_ALLOWED') {
                    // Si expiro el permiso o token
                    currentJwtToken = '';
                    currentUser = '';
                    sessionStorage.removeItem('groogy_user_jwt');
                    sessionStorage.removeItem('groogy_user_name');
                    loadAccessState();
                } else {
                    renderGreetingError({ status: xhr.status, message: err.message }, rem, limit);
                }
            });
    });

    // 2. Pedir Acceso al Administrador (Modal)
    $('#formRequestAccess').on('submit', function (e) {
        e.preventDefault();
        hideCooldownAlert();
        $('#btnSubmitRequest').prop('disabled', true);

        const requestedBy = $('#txtReqName').val().trim();
        const justification = $('#txtReqReason').val().trim();

        submitAccessRequest(requestedBy, justification)
            .done(function () {
                alert('¡Solicitud enviada con éxito! Cuando el administrador te apruebe, podrás ingresar.');
                $('#modalRequestAccess').modal('hide');
                $('#formRequestAccess')[0].reset();
            })
            .fail(function (xhr) {
                const err = xhr.responseJSON || {};
                showCooldownAlert(err.message);
            })
            .always(function () {
                $('#btnSubmitRequest').prop('disabled', false);
            });
    });

    // 3. Entrar por Login (Modal)
    $('#formModalLogin').on('submit', function (e) {
        e.preventDefault();
        hideLoginError();
        $('#btnSubmitLogin').prop('disabled', true);

        const username = $('#txtLoginUsername').val().trim();
        const password = $('#txtLoginPassword').val();

        loginUser(username, password)
            .done(function (response) {
                currentJwtToken = response.token;
                currentUser = response.username;
                sessionStorage.setItem('groogy_user_jwt', currentJwtToken);
                sessionStorage.setItem('groogy_user_name', currentUser);

                $('#modalLogin').modal('hide');
                $('#formModalLogin')[0].reset();
                loadAccessState();
            })
            .fail(function (xhr) {
                const err = xhr.responseJSON || {};
                showLoginError(err.message || 'Usuario o contraseña incorrectos.');
            })
            .always(function () {
                $('#btnSubmitLogin').prop('disabled', false);
            });
    });

    // 4. Cerrar sesión
    $('#btnLogout').on('click', function () {
        currentJwtToken = '';
        currentUser = '';
        sessionStorage.removeItem('groogy_user_jwt');
        sessionStorage.removeItem('groogy_user_name');
        loadAccessState();
    });
}

// Iniciar al cargar el DOM con jQuery
$(function () {
    initializePortal();
});
