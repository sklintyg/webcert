/**
 * The classes for a wrapper around backend HTML, so that its lists get IDS's bullets and numbers
 * (`ids-bullet-list` and `ids-numbered-list`: disc and decimal, a 1.5rem indent) over Tailwind
 * Preflight's `list-style: none`. IDS styles a list only by a class on the list itself, which
 * backend HTML does not carry. No text size: the lists take their wrapper's.
 */
export const HTML_LIST_CLASSES = '[&_ol]:ml-6 [&_ol]:list-decimal [&_ul]:ml-6 [&_ul]:list-disc'
