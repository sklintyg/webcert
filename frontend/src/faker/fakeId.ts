import faker from 'faker/locale/en'

export function fakeId() {
  return faker.random.alpha({ count: 5 })
}
