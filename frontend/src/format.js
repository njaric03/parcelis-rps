const numberFormat = new Intl.NumberFormat('sr-Latn-RS')
const dateFormat = new Intl.DateTimeFormat('sr-Latn-RS', { dateStyle: 'medium', timeStyle: 'short' })

export function formatArea(area) {
  return area === null ? 'Nepoznato' : `${numberFormat.format(area)} m²`
}

export function formatPrice(price) {
  return price === null ? 'Nepoznato' : `${numberFormat.format(price)} EUR`
}

export function formatDate(date) {
  return dateFormat.format(new Date(date))
}
