/**
 * A decimal value as certificate-service's `DoubleFormatter` writes it, without the unit: a decimal
 * comma, and `,0` on a whole number, which JavaScript's `String(2)` leaves out. Never padded to the
 * element's number of decimals.
 */
export const formatDouble = (value: number): string => (Number.isInteger(value) ? `${value},0` : String(value).replace('.', ','))
