(function (globalScope) {
	'use strict';

	const DEVICE_TOKEN_STORAGE_KEY = 'traceflow_device_token';
	const SESSION_ID_STORAGE_KEY = 'traceflow_session_id';
	const DEFAULT_EVENTS_PATH = '/api/monitoring-events';
	const DEFAULT_ACTIONS_PATH = '/api/monitored-actions/sdk';

	const memoryStorage = {
		deviceToken: null,
		sessionId: null
	};

	const state = {
		initialized: false,
		endpoint: null,
		apiKey: null,
		userId: null,
		autoTrackPageView: true,
		autoTrackPageLeave: true,
		debug: false,
		pageLeaveListenerAttached: false,
		actionsEndpoint: null,
		monitoredActions: [],
		actionListenerCleanups: []
	};

	function logDebug(message, details) {
		if (!state.debug || typeof console === 'undefined') {
			return;
		}

		if (typeof details !== 'undefined') {
			console.debug('[TraceFlow SDK] ' + message, details);
			return;
		}

		console.debug('[TraceFlow SDK] ' + message);
	}

	function logWarning(message, error) {
		if (!state.debug || typeof console === 'undefined') {
			return;
		}

		if (typeof error !== 'undefined') {
			console.warn('[TraceFlow SDK] ' + message, error);
			return;
		}

		console.warn('[TraceFlow SDK] ' + message);
	}

	function generateIdentifier(prefix) {
		if (globalScope.crypto && typeof globalScope.crypto.randomUUID === 'function') {
			return prefix ? prefix + '-' + globalScope.crypto.randomUUID() : globalScope.crypto.randomUUID();
		}

		const randomSegment = Math.random().toString(36).slice(2, 12);
		const timestampSegment = Date.now().toString(36);
		const baseIdentifier = timestampSegment + '-' + randomSegment;

		return prefix ? prefix + '-' + baseIdentifier : baseIdentifier;
	}

	function readFromStorage(storageType, key) {
		try {
			const storage = globalScope[storageType];

			if (!storage) {
				return null;
			}

			return storage.getItem(key);
		} catch (error) {
			logWarning('Storage indisponivel para leitura: ' + storageType, error);
			return null;
		}
	}

	function writeToStorage(storageType, key, value) {
		try {
			const storage = globalScope[storageType];

			if (!storage) {
				return false;
			}

			storage.setItem(key, value);
			return true;
		} catch (error) {
			logWarning('Storage indisponivel para escrita: ' + storageType, error);
			return false;
		}
	}

	function getOrCreateDeviceToken() {
		const storedToken = readFromStorage('localStorage', DEVICE_TOKEN_STORAGE_KEY);

		if (storedToken) {
			memoryStorage.deviceToken = storedToken;
			return storedToken;
		}

		if (memoryStorage.deviceToken) {
			return memoryStorage.deviceToken;
		}

		const generatedToken = generateIdentifier('dev');

		memoryStorage.deviceToken = generatedToken;
		writeToStorage('localStorage', DEVICE_TOKEN_STORAGE_KEY, generatedToken);

		return generatedToken;
	}

	function getOrCreateSessionId() {
		const storedSessionId = readFromStorage('sessionStorage', SESSION_ID_STORAGE_KEY);

		if (storedSessionId) {
			memoryStorage.sessionId = storedSessionId;
			return storedSessionId;
		}

		if (memoryStorage.sessionId) {
			return memoryStorage.sessionId;
		}

		const generatedSessionId = generateIdentifier('sess');

		memoryStorage.sessionId = generatedSessionId;
		writeToStorage('sessionStorage', SESSION_ID_STORAGE_KEY, generatedSessionId);

		return generatedSessionId;
	}

	function resolveTimezone() {
		try {
			if (typeof Intl !== 'undefined' && Intl.DateTimeFormat) {
				return Intl.DateTimeFormat().resolvedOptions().timeZone || null;
			}
		} catch (error) {
			logWarning('Nao foi possivel resolver o timezone.', error);
		}

		return null;
	}

	function resolveScreenResolution() {
		const screenInfo = globalScope.screen;

		if (!screenInfo || typeof screenInfo.width !== 'number' || typeof screenInfo.height !== 'number') {
			return null;
		}

		return screenInfo.width + 'x' + screenInfo.height;
	}

	function collectVisitorDevice() {
		const navigatorInfo = globalScope.navigator || {};

		const visitorDevice = {
			deviceToken: getOrCreateDeviceToken(),
			userAgent: navigatorInfo.userAgent || null,
			language: navigatorInfo.language || null,
			timezone: resolveTimezone(),
			screenResolution: resolveScreenResolution()
		};

		if (state.userId) {
			visitorDevice.userId = state.userId;
		}

		return visitorDevice;
	}

	function buildEventPayload(eventType, requestData) {
		const locationInfo = globalScope.location || {};
		const documentInfo = globalScope.document || {};

		const payload = {
			visitorDevice: collectVisitorDevice(),
			sessionId: getOrCreateSessionId(),
			eventType: eventType,
			pageUrl: locationInfo.href || null,
			referrer: documentInfo.referrer || null,
			occurredAt: new Date().toISOString()
		};

		if (requestData && typeof requestData === 'object' && !Array.isArray(requestData)) {
			payload.requestData = requestData;
		}

		return payload;
	}

	function resolveEndpoint(config) {
		if (config.endpoint && typeof config.endpoint === 'string') {
			return config.endpoint.trim();
		}

		if (config.apiBaseUrl && typeof config.apiBaseUrl === 'string') {
			const normalizedBaseUrl = config.apiBaseUrl.trim().replace(/\/+$/, '');

			return normalizedBaseUrl + DEFAULT_EVENTS_PATH;
		}

		return null;
	}

	function sendWithBeacon(endpoint, serializedPayload) {
		const navigatorInfo = globalScope.navigator;

		if (!navigatorInfo || typeof navigatorInfo.sendBeacon !== 'function' || typeof Blob === 'undefined') {
			return false;
		}

		try {
			const payloadBlob = new Blob([serializedPayload], { type: 'application/json' });

			return navigatorInfo.sendBeacon(endpoint, payloadBlob);
		} catch (error) {
			logWarning('Falha ao enviar evento via sendBeacon.', error);
			return false;
		}
	}

	function sendWithFetch(endpoint, serializedPayload, useKeepalive) {
		if (typeof globalScope.fetch !== 'function') {
			logWarning('API fetch indisponivel neste ambiente.');
			return Promise.resolve(false);
		}

		try {
			const headers = {
				'Content-Type': 'application/json'
			};

			if (state.apiKey) {
				headers['X-API-Key'] = state.apiKey;
			}

			return globalScope.fetch(endpoint, {
				method: 'POST',
				headers: headers,
				body: serializedPayload,
				keepalive: Boolean(useKeepalive)
			}).then(function (response) {
				if (!response || !response.ok) {
					logWarning('API retornou status nao esperado ao registrar evento.', response ? response.status : null);
					return false;
				}

				return true;
			}).catch(function (error) {
				logWarning('Falha de rede ao enviar evento de monitoramento.', error);
				return false;
			});
		} catch (error) {
			logWarning('Erro inesperado ao iniciar envio do evento.', error);
			return Promise.resolve(false);
		}
	}

	function handlePageLeave() {
		if (!state.initialized) {
			return;
		}

		track('page_leave', null, { useBeacon: true });
	}

	function attachPageLeaveListener() {
		if (state.pageLeaveListenerAttached || typeof globalScope.addEventListener !== 'function') {
			return;
		}

		globalScope.addEventListener('pagehide', handlePageLeave);
		state.pageLeaveListenerAttached = true;
	}

	function resolveActionsEndpoint(options) {
		if (options.actionsEndpoint && typeof options.actionsEndpoint === 'string' && options.actionsEndpoint.trim()) {
			return options.actionsEndpoint.trim();
		}

		if (options.apiBaseUrl && typeof options.apiBaseUrl === 'string' && options.apiBaseUrl.trim()) {
			return options.apiBaseUrl.trim().replace(/\/+$/, '') + DEFAULT_ACTIONS_PATH;
		}

		if (state.endpoint && state.endpoint.indexOf(DEFAULT_EVENTS_PATH) !== -1) {
			return state.endpoint.replace(DEFAULT_EVENTS_PATH, DEFAULT_ACTIONS_PATH);
		}

		return null;
	}

	function matchesUrlPattern(urlPattern) {
		if (!urlPattern || typeof urlPattern !== 'string' || !urlPattern.trim()) {
			return true;
		}

		if (!globalScope.location) {
			return true;
		}

		const normalizedPattern = urlPattern.trim();
		const currentPath = globalScope.location.pathname || '';
		const currentHref = globalScope.location.href || '';

		return currentPath.indexOf(normalizedPattern) !== -1 || currentHref.indexOf(normalizedPattern) !== -1;
	}

	function detachMonitoredActionListeners() {
		state.actionListenerCleanups.forEach(function (cleanup) {
			try {
				cleanup();
			} catch (error) {
				logWarning('Falha ao remover listener de acao monitorada.', error);
			}
		});
		state.actionListenerCleanups = [];
	}

	function attachMonitoredActionListeners(actions) {
		detachMonitoredActionListeners();

		if (!globalScope.document || typeof globalScope.document.addEventListener !== 'function') {
			return;
		}

		if (!Array.isArray(actions) || actions.length === 0) {
			return;
		}

		const triggerTypes = [];

		actions.forEach(function (action) {
			const type = (action && action.triggerType ? String(action.triggerType).trim().toLowerCase() : 'click');

			if (triggerTypes.indexOf(type) === -1) {
				triggerTypes.push(type);
			}
		});

		triggerTypes.forEach(function (triggerType) {
			const listener = function (event) {
				const target = event && event.target && typeof event.target.closest === 'function' ? event.target : null;

				if (!target) {
					return;
				}

				actions.forEach(function (action) {
					if (!action || !action.selector) {
						return;
					}

					const actionTrigger = (action.triggerType ? String(action.triggerType).trim().toLowerCase() : 'click');

					if (actionTrigger !== triggerType) {
						return;
					}

					if (!matchesUrlPattern(action.urlPattern)) {
						return;
					}

					try {
						const matchedElement = target.closest(action.selector);

						if (!matchedElement) {
							return;
						}

						track('monitored_action', {
							actionId: action.uuid || null,
							actionName: action.name || null,
							triggerType: actionTrigger,
							selector: action.selector,
							urlPattern: action.urlPattern || null
						});
					} catch (error) {
						logWarning('Seletor invalido para acao monitorada: ' + action.selector, error);
					}
				});
			};

			globalScope.document.addEventListener(triggerType, listener, true);
			state.actionListenerCleanups.push(function () {
				globalScope.document.removeEventListener(triggerType, listener, true);
			});
		});
	}

	function loadRemoteMonitoredActions() {
		if (!state.actionsEndpoint || !state.apiKey || typeof globalScope.fetch !== 'function') {
			return Promise.resolve([]);
		}

		return globalScope.fetch(state.actionsEndpoint, {
			method: 'GET',
			headers: {
				'Accept': 'application/json',
				'X-API-Key': state.apiKey
			}
		})
			.then(function (response) {
				if (!response.ok) {
					logWarning('Nao foi possivel carregar acoes monitoradas: HTTP ' + response.status);
					return [];
				}

				return response.json();
			})
			.then(function (actions) {
				if (!Array.isArray(actions)) {
					return [];
				}

				state.monitoredActions = actions;
				attachMonitoredActionListeners(actions);
				logDebug('Acoes monitoradas carregadas.', { count: actions.length });

				return actions;
			})
			.catch(function (error) {
				logWarning('Falha ao buscar acoes monitoradas remotas.', error);
				return [];
			});
	}

	function init(config) {
		const options = config || {};
		const resolvedEndpoint = resolveEndpoint(options);

		state.debug = Boolean(options.debug);

		if (!resolvedEndpoint) {
			logWarning('Inicializacao ignorada: informe apiBaseUrl ou endpoint.');
			return false;
		}

		state.endpoint = resolvedEndpoint;
		state.actionsEndpoint = resolveActionsEndpoint(options);
		state.apiKey = typeof options.apiKey === 'string' && options.apiKey.trim() ? options.apiKey.trim() : null;
		state.userId = options.userId || null;
		state.autoTrackPageView = options.autoTrackPageView !== false;
		state.autoTrackPageLeave = options.autoTrackPageLeave !== false;
		state.initialized = true;

		logDebug('SDK inicializado.', { endpoint: state.endpoint });

		if (state.autoTrackPageLeave) {
			attachPageLeaveListener();
		}

		if (state.autoTrackPageView) {
			track('page_view');
		}

		if (options.autoLoadActions !== false) {
			loadRemoteMonitoredActions();
		}

		return true;
	}

	function identify(userId) {
		state.userId = userId || null;
		logDebug('Usuario identificado no SDK.', { userId: state.userId });
	}

	function track(eventType, requestData, transportOptions) {
		if (!state.initialized || !state.endpoint) {
			logWarning('Evento ignorado: inicialize o SDK antes de chamar track().');
			return Promise.resolve(false);
		}

		if (!eventType || typeof eventType !== 'string' || !eventType.trim()) {
			logWarning('Evento ignorado: eventType deve ser uma string nao vazia.');
			return Promise.resolve(false);
		}

		const options = transportOptions || {};
		const payload = buildEventPayload(eventType.trim(), requestData);
		const serializedPayload = JSON.stringify(payload);

		logDebug('Enviando evento: ' + payload.eventType, payload);

		if (options.useBeacon && !state.apiKey && sendWithBeacon(state.endpoint, serializedPayload)) {
			return Promise.resolve(true);
		}

		return sendWithFetch(state.endpoint, serializedPayload, options.useBeacon || options.keepalive);
	}

	function reset() {
		if (state.pageLeaveListenerAttached && typeof globalScope.removeEventListener === 'function') {
			globalScope.removeEventListener('pagehide', handlePageLeave);
		}

		detachMonitoredActionListeners();

		state.initialized = false;
		state.endpoint = null;
		state.actionsEndpoint = null;
		state.apiKey = null;
		state.userId = null;
		state.autoTrackPageView = true;
		state.autoTrackPageLeave = true;
		state.debug = false;
		state.pageLeaveListenerAttached = false;
		state.monitoredActions = [];
		memoryStorage.deviceToken = null;
		memoryStorage.sessionId = null;
	}

	const TraceFlowSDK = {
		init: init,
		track: track,
		identify: identify,
		getDeviceToken: getOrCreateDeviceToken,
		getSessionId: getOrCreateSessionId,
		reset: reset
	};

	if (typeof module !== 'undefined' && module.exports) {
		module.exports = TraceFlowSDK;
	}

	globalScope.TraceFlow = TraceFlowSDK;
})(typeof window !== 'undefined' ? window : globalThis);
