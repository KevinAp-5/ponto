
import { StyleSheet } from 'react-native';

import { colors } from '../../theme/colors';
import { spacing } from '../../theme/spacing';

export const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: colors.background,
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.xl,
  },

  header: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    marginBottom: spacing.xl,
  },

  backButton: {
    width: 42,
    height: 42,
    borderRadius: 12,
    backgroundColor: colors.surface,
    alignItems: 'center',
    justifyContent: 'center',
  },

  headerTitle: {
    color: colors.primary,
    fontSize: 18,
    fontWeight: '700',
  },

  headerSubtitle: {
    color: colors.textSecondary,
    fontSize: 12,
    marginTop: 2,
  },

  introduction: {
    marginBottom: spacing.lg,
  },

  title: {
    color: colors.primary,
    fontSize: 25,
    fontWeight: '700',
  },

  description: {
    color: colors.textSecondary,
    fontSize: 14,
    lineHeight: 21,
    marginTop: spacing.sm,
  },

  searchContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: colors.surface,
    borderRadius: 12,
    paddingHorizontal: spacing.md,
    height: 52,
    borderWidth: 1,
    borderColor: colors.border,
    gap: spacing.sm,
  },

  searchInput: {
    flex: 1,
    color: colors.text,
    fontSize: 14,
  },

  listHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: spacing.xl,
    marginBottom: spacing.md,
  },

  listTitle: {
    color: colors.text,
    fontSize: 15,
    fontWeight: '600',
  },

  employeeCount: {
    color: colors.success,
    fontSize: 12,
    fontWeight: '600',
  },

  listContent: {
    gap: spacing.md,
    paddingBottom: spacing.lg,
  },

  employeeCard: {
    backgroundColor: colors.surface,
    borderRadius: 14,
    padding: spacing.md,
    borderWidth: 1,
    borderColor: colors.border,
  },

  employeeInfo: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
  },

  avatar: {
    width: 46,
    height: 46,
    borderRadius: 14,
    backgroundColor: colors.surfaceSecondary,
    alignItems: 'center',
    justifyContent: 'center',
  },

  employeeDetails: {
    flex: 1,
    gap: 3,
  },

  employeeName: {
    color: colors.text,
    fontSize: 14,
    fontWeight: '600',
  },

  employeePosition: {
    color: colors.textSecondary,
    fontSize: 12,
  },

  statusContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    marginTop: 3,
  },

  statusDot: {
    width: 7,
    height: 7,
    borderRadius: 4,
  },

  statusText: {
    fontSize: 11,
    fontWeight: '500',
  },

  historyButton: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 6,
    borderTopWidth: 1,
    borderTopColor: colors.divider,
    marginTop: spacing.md,
    paddingTop: spacing.md,
  },

  historyButtonText: {
    color: colors.primary,
    fontSize: 12,
    fontWeight: '600',
  },

  emptyContainer: {
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: spacing.xxl,
    gap: spacing.sm,
  },

  emptyTitle: {
    color: colors.text,
    fontWeight: '600',
    fontSize: 15,
  },

  emptyDescription: {
    color: colors.textSecondary,
    fontSize: 13,
  },

  footer: {
    color: colors.textLight,
    fontSize: 11,
    textAlign: 'center',
    paddingVertical: spacing.md,
  },
});
