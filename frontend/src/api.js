import { getToken } from './auth.js'

// Jedino mesto koje zove backend. Metode se zovu isto kao u kontrolerima.

async function request(method, path, body) {
  const response = await fetch(`/api${path}`, {
    method,
    headers: {
      Authorization: `Bearer ${await getToken()}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(body),
  })
  if (!response.ok) throw new Error(await readErrorMessage(response))
  return response.status === 204 ? null : response.json()
}

/** Backend poruku o grešci šalje u polju detail. */
async function readErrorMessage(response) {
  const problem = await response.json().catch(() => null)
  if (problem?.detail) return problem.detail
  if (response.status === 403) return 'Nemate pravo na ovu radnju.'
  return 'Server trenutno ne odgovara. Pokušajte ponovo.'
}

export const caseFileApi = {
  findAll: () => request('GET', '/case-files'),
  findById: (id) => request('GET', `/case-files/${id}`),
  create: (caseFile) => request('POST', '/case-files', caseFile),
  update: (id, caseFile) => request('PUT', `/case-files/${id}`, caseFile),
  delete: (id) => request('DELETE', `/case-files/${id}`),
  addCandidate: (id, locationId) => request('POST', `/case-files/${id}/candidates`, { locationId }),
  removeCandidate: (id, locationId) => request('DELETE', `/case-files/${id}/candidates/${locationId}`),
  sendToReview: (id) => request('POST', `/case-files/${id}/send-to-review`),
  approve: (id, comment) => request('POST', `/case-files/${id}/approve`, { comment }),
  returnForChanges: (id, comment) => request('POST', `/case-files/${id}/return-for-changes`, { comment }),
}

export const locationApi = {
  findAll: () => request('GET', '/locations'),
  findById: (id) => request('GET', `/locations/${id}`),
  create: (location) => request('POST', '/locations', location),
  update: (id, location) => request('PUT', `/locations/${id}`, location),
  delete: (id) => request('DELETE', `/locations/${id}`),
}
