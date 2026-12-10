
import { StyleSheet } from 'react-native';
import { colors } from '../../theme/colors';
import { spacing } from '../../theme/spacing';

export const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: colors.background,
    padding: spacing.lg,
    justifyContent: 'space-between',
  },

  brand: {
    color: colors.primary,
    fontSize: 22,
    fontWeight: '700',
    letterSpacing: 2,
    marginTop: spacing.xl,
  },

  subtitle: {
    color: colors.textSecondary,
    fontSize: 11,
    letterSpacing: 2,
  },

  welcome: {
    alignItems: 'center',
    gap: spacing.sm,
  },

  title: {
    color: colors.primary,
    fontSize: 28,
    fontWeight: '700',
  },

  description: {
    color: colors.textSecondary,
    fontSize: 15,
  },

  button: {
    backgroundColor: colors.primary,
    padding: spacing.lg,
    borderRadius: 12,
    alignItems: 'center',
  },

  buttonText: {
    color: colors.textOnPrimary,
    fontSize: 16,
    fontWeight: '600',
  },

  footer: {
    textAlign: 'center',
    color: colors.textLight,
    fontSize: 12,
    marginBottom: spacing.md,
  },
});
