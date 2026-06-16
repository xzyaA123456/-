const API_BASE = 'http://localhost:8080/api';

const api = {
    async request(url, data = {}, method = 'POST') {
        try {
            const controller = new AbortController();
            const timeoutId = setTimeout(() => controller.abort(), 10000);

            const params = new URLSearchParams();
            params.append('action', data.action || '');
            delete data.action;
            for (const key in data) {
                if (data[key] !== null && data[key] !== undefined && data[key] !== '') {
                    params.append(key, data[key]);
                }
            }
            console.log('API Request:', url, params.toString());
            const response = await fetch(url, {
                method: method,
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: params.toString(),
                signal: controller.signal
            });
            clearTimeout(timeoutId);
            if (!response.ok) {
                console.error('HTTP Error:', response.status, response.statusText);
                return { resCode: response.status, resMsg: '服务器错误: ' + response.status };
            }
            const result = await response.json();
            console.log('API Response:', result);
            return result;
        } catch (error) {
            console.error('API Error:', error);
            return { resCode: 10001, resMsg: '请求失败: ' + error.message };
        }
    },

    studio: {
        list: (name) => api.request(API_BASE + '/StudioServlet', { action: 'list', name }),
        get: (id) => api.request(API_BASE + '/StudioServlet', { action: 'get', id }),
        add: (data) => api.request(API_BASE + '/StudioServlet', { action: 'add', ...data }),
        update: (data) => api.request(API_BASE + '/StudioServlet', { action: 'update', ...data }),
        delete: (id) => api.request(API_BASE + '/StudioServlet', { action: 'delete', id })
    },

    play: {
        list: (name, type) => api.request(API_BASE + '/PlayServlet', { action: 'list', name, type }),
        get: (id) => api.request(API_BASE + '/PlayServlet', { action: 'get', id }),
        ranking: (period) => api.request(API_BASE + '/PlayServlet', { action: 'ranking', period }),
        add: (data) => api.request(API_BASE + '/PlayServlet', { action: 'add', ...data }),
        update: (data) => api.request(API_BASE + '/PlayServlet', { action: 'update', ...data }),
        delete: (id) => api.request(API_BASE + '/PlayServlet', { action: 'delete', id })
    },

    schedule: {
        list: (playId, studioId) => api.request(API_BASE + '/ScheduleServlet', { action: 'list', playId, studioId }),
        get: (id) => api.request(API_BASE + '/ScheduleServlet', { action: 'get', id }),
        add: (data) => api.request(API_BASE + '/ScheduleServlet', { action: 'add', ...data }),
        update: (data) => api.request(API_BASE + '/ScheduleServlet', { action: 'update', ...data }),
        delete: (id) => api.request(API_BASE + '/ScheduleServlet', { action: 'delete', id })
    },

    ticket: {
        get: (id) => api.request(API_BASE + '/TicketServlet', { action: 'get', ticketId: id }),
        listBySchedule: (scheduleId) => api.request(API_BASE + '/TicketServlet', { action: 'listBySchedule', scheduleId }),
        lock: (ticketId) => api.request(API_BASE + '/TicketServlet', { action: 'lock', ticketId }),
        unlock: (ticketId) => api.request(API_BASE + '/TicketServlet', { action: 'unlock', ticketId }),
        batchUnlock: (ticketIds) => api.request(API_BASE + '/TicketServlet', { action: 'batchUnlock', ticketIds: ticketIds.join(',') }),
        buy: (ticketIds, customerId, type, employeeId) => api.request(API_BASE + '/TicketServlet', { action: 'buy', ticketIds: ticketIds.join(','), customerId, type, employeeId }),
        verify: (ticketId) => api.request(API_BASE + '/TicketServlet', { action: 'verify', ticketId }),
        generate: (scheduleId) => api.request(API_BASE + '/TicketServlet', { action: 'generate', scheduleId }),
        count: (scheduleId) => api.request(API_BASE + '/TicketServlet', { action: 'count', scheduleId })
    },

    employee: {
        list: () => api.request(API_BASE + '/EmployeeServlet', { action: 'list' }),
        get: (id) => api.request(API_BASE + '/EmployeeServlet', { action: 'get', id }),
        login: (username, password) => api.request(API_BASE + '/EmployeeServlet', { action: 'login', username, password }),
        logout: () => api.request(API_BASE + '/EmployeeServlet', { action: 'logout' }),
        add: (data) => api.request(API_BASE + '/EmployeeServlet', { action: 'add', ...data }),
        update: (data) => api.request(API_BASE + '/EmployeeServlet', { action: 'update', ...data }),
        delete: (id) => api.request(API_BASE + '/EmployeeServlet', { action: 'delete', id })
    },

    customer: {
        list: (name) => api.request(API_BASE + '/CustomerServlet', { action: 'list', name }),
        get: (id) => api.request(API_BASE + '/CustomerServlet', { action: 'get', id }),
        register: (data) => api.request(API_BASE + '/CustomerServlet', { action: 'register', ...data }),
        login: (username, password) => api.request(API_BASE + '/CustomerServlet', { action: 'login', username, password }),
        logout: () => api.request(API_BASE + '/CustomerServlet', { action: 'logout' }),
        update: (data) => api.request(API_BASE + '/CustomerServlet', { action: 'update', ...data })
    },

    review: {
        list: () => api.request(API_BASE + '/ReviewServlet', { action: 'list' }),
        add: (customerId, rating, playId, content) => api.request(API_BASE + '/ReviewServlet', { action: 'add', customerId, rating, playId, content })
    },

    sale: {
        list: (startDate, endDate) => api.request(API_BASE + '/SaleServlet', { action: 'list', startDate, endDate }),
        listByCustomer: (customerId) => api.request(API_BASE + '/SaleServlet', { action: 'listByCustomer', customerId }),
        get: (saleId) => api.request(API_BASE + '/SaleServlet', { action: 'get', saleId }),
        listItems: (saleId) => api.request(API_BASE + '/SaleServlet', { action: 'listItemsBySale', saleId }),
        create: (ticketIds, customerId, type) => api.request(API_BASE + '/SaleServlet', { action: 'create', ticketIds: ticketIds.join(','), customerId, type }),
        pay: (saleId) => api.request(API_BASE + '/SaleServlet', { action: 'pay', saleId }),
        cancelOrder: (saleId) => api.request(API_BASE + '/SaleServlet', { action: 'cancelOrder', saleId }),
        refund: (saleId) => api.request(API_BASE + '/SaleServlet', { action: 'refund', saleId }),
        refundTicket: (saleId, ticketId) => api.request(API_BASE + '/SaleServlet', { action: 'refundTicket', saleId, ticketIds: ticketId }),
        dailySales: (date) => api.request(API_BASE + '/SaleServlet', { action: 'dailySales', date })
    }
};

function showAlert(message, type = 'success') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type}`;
    alertDiv.textContent = message;
    document.body.insertBefore(alertDiv, document.body.firstChild);
    setTimeout(() => alertDiv.remove(), 3000);
}

function showModal(modalId) {
    document.getElementById(modalId).classList.add('show');
}

function hideModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return d.toLocaleString('zh-CN');
}

function getStatusText(status, type = 'normal') {
    if (type === 'studio' || type === 'play' || type === 'employee' || type === 'customer') {
        return status === 1 ? '正常' : '禁用';
    }
    if (type === 'ticket') {
        const map = { 1: '待售', 2: '已锁定', 3: '已售出', 4: '已退票' };
        return map[status] || '未知';
    }
    if (type === 'schedule') {
        const map = { 1: '待售票', 2: '售票中', 3: '已开演', 4: '已结束' };
        return map[status] || '未知';
    }
    if (type === 'sale') {
        const map = { 0: '已退款', 1: '已完成', 2: '已取消', 3: '待支付' };
        return map[status] || '未知';
    }
    return status;
}
