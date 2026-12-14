// Srpski nazivi za vrednosti koje backend šalje kao enum.

export const statusLabels = {
  IN_PREPARATION: 'U pripremi',
  IN_REVIEW: 'Na pregledu',
  APPROVED: 'Odobren',
}

/** Kako se promena stanja čita u istoriji predmeta. */
export const statusChangeLabels = {
  IN_PREPARATION: 'Vraćeno na doradu',
  IN_REVIEW: 'Poslato na pregled',
  APPROVED: 'Odobreno',
}

export const truckAccessLabels = {
  YES: 'Da',
  NO: 'Ne',
  UNKNOWN: 'Nepoznato',
}

export const outcomeLabels = {
  MEETS: 'Zadovoljava',
  FAILS: 'Ne zadovoljava',
  UNKNOWN: 'Nepoznato',
}
