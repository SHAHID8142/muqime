import { Coordinates, CalculationMethod, CalculationParameters, PrayerTimes, Madhab } from 'adhan';

export type PrayerKey = 'fajr' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';
export type CalcMethodId = 'karachi' | 'mwl' | 'isna' | 'umm_al_qura' | 'egyptian';
export type AsrMadhabId = 'hanafi' | 'shafi';

export interface Place {
  name: string;
  latitude: number;
  longitude: number;
}

export const DHAKA: Place = { name: 'ঢাকা', latitude: 23.8103, longitude: 90.4125 };

export const CALC_METHODS: { id: CalcMethodId; nameBn: string; noteBn: string }[] = [
  { id: 'karachi', nameBn: 'বাংলাদেশ ও দক্ষিণ এশিয়া (করাচি)', noteBn: 'বাংলাদেশে সাধারণত এই নিয়মই চলে' },
  { id: 'mwl', nameBn: 'আন্তর্জাতিক সাধারণ নিয়ম (MWL)', noteBn: 'ইউরোপ ও বিভিন্ন দেশে প্রচলিত' },
  { id: 'umm_al_qura', nameBn: 'মক্কা (সৌদি আরব)', noteBn: 'সৌদি আরবের সময় অনুযায়ী' },
  { id: 'egyptian', nameBn: 'মিশর ও মধ্যপ্রাচ্য', noteBn: 'আফ্রিকা ও মধ্যপ্রাচ্যের কিছু দেশ' },
  { id: 'isna', nameBn: 'উত্তর আমেরিকা (ISNA)', noteBn: 'যুক্তরাষ্ট্র ও কানাডার জন্য' },
];

function buildParams(method: CalcMethodId, madhab: AsrMadhabId): CalculationParameters {
  let params: CalculationParameters;
  switch (method) {
    case 'mwl':
      params = CalculationMethod.MuslimWorldLeague();
      break;
    case 'isna':
      params = CalculationMethod.NorthAmerica();
      break;
    case 'umm_al_qura':
      params = CalculationMethod.UmmAlQura();
      break;
    case 'egyptian':
      params = CalculationMethod.Egyptian();
      break;
    case 'karachi':
    default:
      params = CalculationMethod.Karachi();
      break;
  }
  params.madhab = madhab === 'shafi' ? Madhab.Shafi : Madhab.Hanafi;
  return params;
}

// Defaults (owner-approved 2026-12-25): Karachi method, Hanafi Asr.
export function prayerTimesFor(
  place: Place,
  date: Date,
  method: CalcMethodId = 'karachi',
  madhab: AsrMadhabId = 'hanafi'
) {
  const params = buildParams(method, madhab);
  const times = new PrayerTimes(new Coordinates(place.latitude, place.longitude), date, params);
  return {
    fajr: times.fajr,
    sunrise: times.sunrise,
    dhuhr: times.dhuhr,
    asr: times.asr,
    maghrib: times.maghrib,
    isha: times.isha,
  };
}
