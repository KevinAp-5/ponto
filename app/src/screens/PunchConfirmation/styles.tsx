
import { StyleSheet } from 'react-native';
import { colors } from '../../theme/colors';
import { spacing } from '../../theme/spacing';

export const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: colors.background,
    padding: spacing.lg,
    justifyContent: 'center',
  },

  title: {
    color: colors.primary,
    fontSize: 25,
    fontWeight: '700',
  },

  description: {
    color: colors.textSecondary,
    fontSize: 14,
    marginTop: spacing.sm,
  },

  card: {
    backgroundColor: colors.surface,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: colors.border,
    padding: spacing.lg,
    marginTop: spacing.xl,
    gap: spacing.sm,
  },

  label: {
    color: colors.textSecondary,
    fontSize: 11,
    fontWeight: '600',
    marginTop: spacing.sm,
  },

  name: {
    color: colors.primary,
    fontSize: 18,
    fontWeight: '700',
  },

  nextStep: {
    color: colors.text,
    fontSize: 15,
    fontWeight: '600',
  },
});
