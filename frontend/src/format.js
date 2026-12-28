const DATE = { day: 'numeric', month: 'short', year: 'numeric' };

// "2027-03-01" ; T00:00 = heure locale, sinon la date peut reculer d'un jour
export const formatDate = (date) => new Date(`${date}T00:00`).toLocaleDateString('en-GB', DATE);

export const formatDateTime = (dateTime) =>
  new Date(dateTime).toLocaleString('en-GB', { ...DATE, hour: '2-digit', minute: '2-digit' });

export const INTERNSHIP_STATUS = { PLANNED: 'Planned', IN_PROGRESS: 'In progress', COMPLETED: 'Completed' };

export const STEP_STATUS = {
  TODO: { label: 'To do', className: 'label-default' },
  SUBMITTED: { label: 'Waiting for validation', className: 'label-warning' },
  VALIDATED: { label: 'Validated', className: 'label-success' },
  RETURNED: { label: 'Returned', className: 'label-danger' },
};
