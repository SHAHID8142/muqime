import { Place } from '../../../prayer/calc';

export interface CityOption extends Place {
  id: string;
  enName: string;
  regionBn: string;
}

export const BANGLADESH_CITIES: CityOption[] = [
  { id: 'dhaka', name: 'ঢাকা', enName: 'Dhaka', regionBn: 'বাংলাদেশ', latitude: 23.8103, longitude: 90.4125 },
  { id: 'chattogram', name: 'চট্টগ্রাম', enName: 'Chattogram', regionBn: 'বাংলাদেশ', latitude: 22.3569, longitude: 91.7832 },
  { id: 'sylhet', name: 'সিলেট', enName: 'Sylhet', regionBn: 'বাংলাদেশ', latitude: 24.8949, longitude: 91.8687 },
  { id: 'rajshahi', name: 'রাজশাহী', enName: 'Rajshahi', regionBn: 'বাংলাদেশ', latitude: 24.3745, longitude: 88.6042 },
  { id: 'khulna', name: 'খুলনা', enName: 'Khulna', regionBn: 'বাংলাদেশ', latitude: 22.8456, longitude: 89.5403 },
  { id: 'barishal', name: 'বরিশাল', enName: 'Barishal', regionBn: 'বাংলাদেশ', latitude: 22.701, longitude: 90.3535 },
  { id: 'rangpur', name: 'রংপুর', enName: 'Rangpur', regionBn: 'বাংলাদেশ', latitude: 25.7439, longitude: 89.2752 },
  { id: 'mymensingh', name: 'ময়মনসিংহ', enName: 'Mymensingh', regionBn: 'বাংলাদেশ', latitude: 24.7471, longitude: 90.4203 },
  { id: 'cumilla', name: 'কুমিল্লা', enName: 'Cumilla', regionBn: 'বাংলাদেশ', latitude: 23.4607, longitude: 91.1809 },
  { id: 'coxsbazar', name: 'কক্সবাজার', enName: "Cox's Bazar", regionBn: 'বাংলাদেশ', latitude: 21.4272, longitude: 92.0058 },
  { id: 'gazipur', name: 'গাজীপুর', enName: 'Gazipur', regionBn: 'বাংলাদেশ', latitude: 23.9999, longitude: 90.4203 },
  { id: 'narayanganj', name: 'নারায়ণগঞ্জ', enName: 'Narayanganj', regionBn: 'বাংলাদেশ', latitude: 23.6238, longitude: 90.5 },
];

export const DEFAULT_CITY = BANGLADESH_CITIES[0];

export function findCityById(id: string): CityOption {
  return BANGLADESH_CITIES.find((c) => c.id === id) ?? DEFAULT_CITY;
}
