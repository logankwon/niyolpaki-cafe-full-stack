import type { components } from '../api/schema';

export type Schemas = components['schemas'];

type Filled<T> = T extends (infer U)[]
  ? Filled<U>[]
  : T extends object
    ? { [K in keyof T]-?: Filled<Exclude<T[K], undefined>> }
    : T;

export type SessionProfile = Schemas['SessionProfile'];
export type FilledSchema<K extends keyof Schemas> = Filled<Schemas[K]>;
