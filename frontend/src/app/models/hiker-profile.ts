import { SkillLevel } from './hike';
import { Address, EmergencyContact } from './hiker';

export type MembershipStatus = 'ACTIVE' | ' INACTIVE;' ;

export interface HikerProfile {
  email: string;                         
  name: string | null;
  phone: string | null;
  address: Address | null;
  emergencyContact: EmergencyContact | null;
  skillLevel: SkillLevel | null;
  // Admin-only changes but  shown to the hiker
  membershipStatus: MembershipStatus | null;
  certificationNumber: string | null;
  certificationIssueDate: string | null;  
  certificationExpiryDate: string | null;
  organizerLevel: string | null;          
}
