import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({ url: 'http://localhost:8180', realm: 'parcelis', clientId: 'frontend' })

export const currentUser = { username: '', name: '', isAnalyst: false, isReviewer: false }

/** Šalje korisnika na Keycloak stranu za prijavu i iz tokena čita ko je i koju ulogu ima. */
export async function login() {
  await keycloak.init({ onLoad: 'login-required', checkLoginIframe: false })
  currentUser.username = keycloak.tokenParsed.preferred_username
  currentUser.name = keycloak.tokenParsed.name
  currentUser.isAnalyst = keycloak.hasRealmRole('analyst')
  currentUser.isReviewer = keycloak.hasRealmRole('reviewer')
}

/** Token traje nekoliko minuta. Ako ističe za manje od 30 sekundi, prvo se obnavlja. */
export async function getToken() {
  try {
    await keycloak.updateToken(30)
  } catch {
    await keycloak.login()
  }
  return keycloak.token
}

export function logout() {
  keycloak.logout({ redirectUri: window.location.origin })
}
