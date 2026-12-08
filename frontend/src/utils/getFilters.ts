export const getFilter = (type: string): string => {
  if (type === 'grey-500') {
    return 'brightness(0) saturate(100%) invert(38%) sepia(4%) saturate(9%) hue-rotate(326deg) brightness(88%) contrast(80%)'
  } else {
    return 'brightness(0) saturate(100%) invert(100%) sepia(100%) saturate(1%) hue-rotate(326deg) brightness(103%) contrast(101%)'
  }
}
