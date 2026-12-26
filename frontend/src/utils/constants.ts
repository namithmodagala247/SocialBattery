import type { InteractionCategory } from '../types/interaction'

export interface InteractionTypeOption {
  value: InteractionCategory
  label: string
  description: string
  energyHint: string
}

export const INTERACTION_TYPES: InteractionTypeOption[] = [
  {
    value: 'friend',
    label: 'Friend',
    description: 'Time spent with a close friend or buddy',
    energyHint: 'Boosts emotional energy, light social drain',
  },
  {
    value: 'family',
    label: 'Family',
    description: 'Conversation or gathering with family',
    energyHint: 'Gentle social cost, supportive mood boost',
  },
  {
    value: 'stranger',
    label: 'Stranger',
    description: 'Meeting or talking with someone new',
    energyHint: 'Higher social & mental effort',
  },
  {
    value: 'class',
    label: 'Class',
    description: 'Lecture, workshop, or structured learning',
    energyHint: 'Moderate mental & social drain',
  },
  {
    value: 'presentation',
    label: 'Presentation',
    description: 'Public speaking or presenting to a group',
    energyHint: 'High social, mental & emotional drain',
  },
  {
    value: 'group discussion',
    label: 'Group Discussion',
    description: 'Team meeting, study group, or brainstorm',
    energyHint: 'Noticeable mental & social effort',
  },
  {
    value: 'party',
    label: 'Party',
    description: 'Large social event or celebration',
    energyHint: 'High social drain, positive emotional lift',
  },
  {
    value: 'phone call',
    label: 'Phone Call',
    description: 'Voice or video call',
    energyHint: 'Moderate social & mental effort',
  },
  {
    value: 'gaming',
    label: 'Gaming',
    description: 'Relaxing or co-op gaming session',
    energyHint: 'Recharges mental, social & emotional energy',
  },
  {
    value: 'alone time',
    label: 'Alone Time',
    description: 'Quiet personal recharge & solo rest',
    energyHint: 'Strong recharge across all batteries',
  },
]
