import { CrudConfig } from '../shared/crud/crud.model';
import * as Facturation from './facturation/facturation.config';
import * as Maintenance from './maintenance/maintenance.config';
import * as Fret from './fret/fret.config';
import * as Operations from './operations/operations.config';
import * as Parking from './parking/parking.config';
import * as Rh from './rh/rh.config';
import * as Stocks from './stocks/stocks.config';

/**
 * Consistency checks of every CrudPage screen of the staff modules:
 * a mistake in a config (endpoint of another module, wrong permission, duplicated field...)
 * is caught here instead of on screen. Add the config file of each new module to MODULES.
 */
interface ModuleSpec {
  configs: object;
  prefixes: string[];
  permissions: string[];
}

const MODULES: Record<string, ModuleSpec> = {
  operations: { configs: Operations, prefixes: ['/operations/'], permissions: ['VOLS_GERER'] },
  parking: {
    configs: Parking,
    prefixes: ['/parking/', '/transports/', '/location/'],
    permissions: ['PARKING_GERER'],
  },
  facturation: {
    configs: Facturation,
    prefixes: ['/facturation/'],
    permissions: ['FACTURATION_GERER'],
  },
  stocks: { configs: Stocks, prefixes: ['/stocks/'], permissions: ['STOCKS_GERER'] },
  maintenance: {
    configs: Maintenance,
    prefixes: ['/maintenance/', '/incidents'],
    permissions: ['MAINTENANCE_GERER', 'INCIDENTS_GERER', 'INCIDENTS_DECLARER'],
  },
  rh: {
    configs: Rh,
    prefixes: ['/rh/', '/admin/'],
    permissions: ['RH_GERER', 'UTILISATEURS_GERER'],
  },
  fret: {
    configs: Fret,
    prefixes: ['/fret/', '/communication/'],
    permissions: ['FRET_GERER', 'COMMUNICATION_GERER'],
  },
};

function screens(configs: object): [string, CrudConfig][] {
  return Object.entries(configs).filter(
    ([, value]) => typeof value === 'object' && value !== null && 'endpoint' in value,
  ) as [string, CrudConfig][];
}

describe('Staff module screens', () => {
  for (const [module, { configs, prefixes, permissions }] of Object.entries(MODULES)) {
    it(`${module}: endpoints, permission and unique field keys`, () => {
      const list = screens(configs);
      expect(list.length).toBeGreaterThan(3);
      for (const [name, config] of list) {
        expect(
          prefixes.some((prefix) => config.endpoint.startsWith(prefix)),
          `${name}: ${config.endpoint}`,
        ).toBe(true);
        if (config.writePermission) {
          expect(permissions, name).toContain(config.writePermission);
        }
        const keys = config.fields.map((field) => field.key);
        expect(new Set(keys).size, `${name} has duplicated fields`).toBe(keys.length);
        for (const field of [...config.fields, ...(config.filters ?? [])]) {
          if (field.optionsUrl) {
            expect(field.optionsUrl.startsWith('/'), `${name}.${field.key}`).toBe(true);
          }
        }
      }
    });
  }
});
