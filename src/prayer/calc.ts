import { Coordinates, CalculationMethod, PrayerTimes, Madhab } from 'adhan';

export type PrayerKey = 'fajr' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';
export interface Place { name: string; latitude: number; longitude: number; }
export const DHAKA: Place = { name: 'ঢাকা', latitude: 23.8103, longitude: 90.4125 };

// Defaults (owner-approved 2026-12-25): Karachi method, Hanafi Asr.
// Both changeable in Settings later.
export function prayerTimesFor(place: Place, date: Date) {
  const params = CalculationMethod.Karachi();
  params.madhab = Madhab.Hanafi;
  const times = new PrayerTimes(new Coordinates(place.latitude, place.longitude), date, params);
  return {
    fajr: times.fajr, sunrise: times.sunrise, dhuhr: times.dhuhr,
    asr: times.asr, maghrib: times.maghrib, isha: times.isha,
  };
}
