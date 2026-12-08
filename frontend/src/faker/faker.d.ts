// The builders import faker's English locale alone: the package's main entry loads every locale,
// which takes about two seconds in each test file. @types/faker declares this module too, but only
// in a global declaration that tsconfig's `types` leaves out, so it is declared here.
declare module 'faker/locale/en' {
  import faker = require('faker')

  export = faker
}
