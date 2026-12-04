// Mirrors RegisterHikerForm / AddressDto / EmergencyContactDto on the backend.
import { SkillLevel } from './hike';

export interface Address {
  street: string;
  city: string;
  postalCode: string;
  unitNumber: string | null;
}

export interface EmergencyContact {
  name: string;
  phone: string;
}

/** Body of POST /api/hikers/register (RegisterHikerForm). */
export interface RegisterHikerRequest {
  invitationCode: string;
  email: string;
  password: string;
  name: string;
  phone: string;
  address: Address;
  dateOfBirth: string;        // "yyyy-MM-dd" -> LocalDate
  emergencyContact: EmergencyContact;
  skillLevel: SkillLevel;
  waiverAccepted: boolean;
  guardianName: string | null;
}

/** RegisteredHikerResponse from AuthController. */
export interface RegisteredHiker {
  hikerId: string;
}