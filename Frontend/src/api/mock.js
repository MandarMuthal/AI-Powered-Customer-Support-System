// Demo data so the UI works before the Spring Boot backend is ready.
const wait = (v, ms = 400) => new Promise(r => setTimeout(() => r(structuredClone(v)), ms))
const now = Date.now(), h = 3600e3
export const users = {
  'customer@demo.com': { name: 'Piyush Butle', role: 'CUSTOMER' },
  'admin@demo.com': { name: 'Mandar', role: 'ADMIN' },
}
let complaints = [
  { id: 1, ticketId: 'TKT-2026-000123', subject: 'Charged twice for my order', description: 'I was charged twice for order #4471. Please refund the extra amount.', status: 'IN_PROGRESS', priority: 'HIGH', category: 'Billing and Payments', department: 'Billing', sentiment: 'NEGATIVE', confidence: 0.92, summary: 'Customer was double-charged for one order and wants a refund.', assignedTo: 'Arjun Mehta', createdAt: now - 30 * h, slaDueAt: now + 3 * h, aiReview: false,
    timeline: [{ status: 'SUBMITTED', at: now - 30 * h, note: 'Complaint received' }, { status: 'ASSIGNED', at: now - 29 * h, note: 'Assigned to Billing' }, { status: 'IN_PROGRESS', at: now - 20 * h, note: 'Checking payment records' }],
    replies: [{ by: 'Arjun Mehta', text: 'Hi Riya, we are checking the payment records and will update you soon.', at: now - 20 * h, internal: false }] },
  { id: 2, ticketId: 'TKT-2026-000124', subject: 'App crashes on login', description: 'The mobile web app freezes right after I enter my password.', status: 'ASSIGNED', priority: 'MEDIUM', category: 'Technical Issue', department: 'Technical Support', sentiment: 'NEUTRAL', confidence: 0.81, summary: 'Login page freezes after password entry.', assignedTo: 'Arjun Mehta', createdAt: now - 8 * h, slaDueAt: now + 40 * h, aiReview: false,
    timeline: [{ status: 'SUBMITTED', at: now - 8 * h, note: 'Complaint received' }, { status: 'ASSIGNED', at: now - 7 * h, note: 'Assigned to Technical Support' }], replies: [] },
  { id: 3, ticketId: 'TKT-2026-000125', subject: 'Unauthorised transaction on my account', description: 'There is a transaction I did not make. This looks like fraud.', status: 'ESCALATED', priority: 'CRITICAL', category: 'Account and Access', department: 'General Support', sentiment: 'NEGATIVE', confidence: 0.55, summary: 'Possible fraud: unknown transaction.', assignedTo: null, createdAt: now - 12 * h, slaDueAt: now - 2 * h, aiReview: true,
    timeline: [{ status: 'SUBMITTED', at: now - 12 * h, note: 'Complaint received' }, { status: 'ESCALATED', at: now - 2 * h, note: 'SLA breached' }], replies: [] },
  { id: 4, ticketId: 'TKT-2026-000110', subject: 'Late delivery of parcel', description: 'My parcel is five days late.', status: 'RESOLVED', priority: 'LOW', category: 'Delivery and Logistics', department: 'Customer Care', sentiment: 'NEUTRAL', confidence: 0.88, summary: 'Parcel delayed by five days.', assignedTo: 'Arjun Mehta', createdAt: now - 90 * h, slaDueAt: now - 18 * h, aiReview: false,
    timeline: [{ status: 'SUBMITTED', at: now - 90 * h, note: 'Complaint received' }, { status: 'RESOLVED', at: now - 40 * h, note: 'Parcel delivered' }], replies: [] },
]
const faqs = [
  { k: ['submit', 'raise', 'file'], a: 'Go to “Raise Complaint”, enter a subject and description, and you will get a Ticket ID right away.' },
  { k: ['track', 'status'], a: 'Open “My Complaints” and select a ticket, or send me your Ticket ID (e.g. TKT-2026-000123).' },
  { k: ['time', 'long', 'sla'], a: 'Typical resolution targets: Critical 8h, High 24h, Medium 48h, Low 72h.' },
]
export const mock = {
  login: async (email) => { const u = users[email]; if (!u) throw { response: { status: 401, data: { message: 'Invalid email or password' } } }; return wait({ token: 'demo', ...u, email }) },
  register: () => wait({ ok: true }),
  myComplaints: () => wait(complaints),
  complaint: (id) => wait(complaints.find(c => c.id === +id)),
  track: (t) => { const c = complaints.find(c => c.ticketId === t.trim().toUpperCase()); return c ? wait(c) : Promise.reject({ response: { status: 404, data: { message: 'Ticket not found' } } }) },
  submit: (d) => { const c = { id: complaints.length + 1, ticketId: `TKT-2026-${String(125 + complaints.length).padStart(6, '0')}`, ...d, status: 'SUBMITTED', priority: 'MEDIUM', category: 'Unclassified', department: 'General Support', sentiment: 'NEUTRAL', confidence: 0, summary: 'AI analysis in progress…', assignedTo: null, createdAt: Date.now(), slaDueAt: Date.now() + 48 * h, aiReview: false, timeline: [{ status: 'SUBMITTED', at: Date.now(), note: 'Complaint received' }], replies: [] }; complaints = [c, ...complaints]; return wait(c, 700) },
  update: (id, patch) => { complaints = complaints.map(c => c.id === +id ? { ...c, ...patch } : c); return wait(complaints.find(c => c.id === +id)) },
  reply: (id, text, internal) => { complaints = complaints.map(c => c.id === +id ? { ...c, replies: [...c.replies, { by: 'Arjun Mehta', text, at: Date.now(), internal }] } : c); return wait(complaints.find(c => c.id === +id)) },
  aiSuggestion: (id) => { const c = complaints.find(c => c.id === +id); return wait({ text: `Dear ${'Riya Sharma'},\n\nThank you for contacting us about “${c.subject}”. We are sorry for the inconvenience. Our ${c.department} team is reviewing it and will update you shortly.\n\nKind regards,\nSupport Team` }, 1200) },
  chat: (msg) => { const m = msg.toLowerCase(); const t = m.match(/tkt-\d{4}-\d{6}/i); if (t) { const c = complaints.find(c => c.ticketId === t[0].toUpperCase()); return wait({ text: c ? `Ticket ${c.ticketId} is currently ${c.status.replace('_', ' ')}.` : 'Ticket not found.' }, 800) } const f = faqs.find(f => f.k.some(k => m.includes(k))); return wait({ text: f ? f.a : 'I can only help with complaint-related questions. Would you like to raise a complaint?' }, 900) },
  adminDashboard: () => wait({ total: complaints.length, open: complaints.filter(c => !['RESOLVED', 'CLOSED'].includes(c.status)).length, resolvedToday: 1, escalated: complaints.filter(c => c.status === 'ESCALATED').length, unassigned: complaints.filter(c => !c.assignedTo).length, avgResolution: '31h', list: complaints }),
  analytics: () => wait({
    volume: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map((d, i) => ({ d, n: [12, 19, 15, 24, 18, 9, 7][i] })),
    category: [{ n: 'Billing', v: 34 }, { n: 'Technical', v: 28 }, { n: 'Delivery', v: 20 }, { n: 'Account', v: 12 }, { n: 'Other', v: 6 }],
    sentiment: [{ n: 'Negative', v: 46 }, { n: 'Neutral', v: 41 }, { n: 'Positive', v: 13 }],
    sla: 87, escalations: 6, aiFailed: 4, aiOverridden: 11 }),
}
