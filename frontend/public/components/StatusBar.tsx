import { HTMLAttributes, forwardRef } from 'react'

interface StatusBarProps extends HTMLAttributes<HTMLElement> {
  userName?: string
  avatarUrl?: string
  onToggleTheme?: () => void
  theme?: 'light' | 'dark'
}

const StatusBar = forwardRef<HTMLElement, StatusBarProps>(
  ({ userName, avatarUrl, onToggleTheme, theme = 'light', className = '', ...rest }, ref) => {
    const initials = (userName || '?').slice(0, 2).toUpperCase()

    return (
      <header
        ref={ref}
        className={[
          'sticky top-0 z-50 w-full',
          'bg-white/80 dark:bg-slate-900/80 backdrop-blur-lg border-b border-slate-200/60 dark:border-slate-700/50',
          'px-4 sm:px-6 h-14 flex items-center justify-between',
          className,
        ].join(' ')}
        {...rest}
      >
        {/* Left: brand */}
        <div className="flex items-center gap-2">
          <svg className="w-6 h-6 text-sky-500" viewBox="0 0 24 24" fill="currentColor">
            <rect x="3" y="3" width="7" height="7" rx="1.5" />
            <rect x="14" y="3" width="7" height="7" rx="1.5" opacity="0.6" />
            <rect x="3" y="14" width="7" height="7" rx="1.5" opacity="0.4" />
            <rect x="14" y="14" width="7" height="7" rx="1.5" opacity="0.8" />
          </svg>
          <span className="text-sm font-semibold text-slate-800 dark:text-slate-100 tracking-tight">
            任务看板
          </span>
        </div>

        {/* Right: theme toggle + avatar */}
        <div className="flex items-center gap-3">
          {/* Theme toggle */}
          <button
            onClick={onToggleTheme}
            className={[
              'relative w-9 h-9 flex items-center justify-center rounded-lg',
              'text-slate-500 hover:text-slate-700 hover:bg-slate-100',
              'dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-800',
              'transition-all duration-200 active:scale-90',
              'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-500',
            ].join(' ')}
            aria-label="切换主题"
          >
            {theme === 'light' ? (
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" />
              </svg>
            ) : (
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="12" cy="12" r="5" />
                <line x1="12" y1="1" x2="12" y2="3" />
                <line x1="12" y1="21" x2="12" y2="23" />
                <line x1="4.22" y1="4.22" x2="5.64" y2="5.64" />
                <line x1="18.36" y1="18.36" x2="19.78" y2="19.78" />
                <line x1="1" y1="12" x2="3" y2="12" />
                <line x1="21" y1="12" x2="23" y2="12" />
                <line x1="4.22" y1="19.78" x2="5.64" y2="18.36" />
                <line x1="18.36" y1="5.64" x2="19.78" y2="4.22" />
              </svg>
            )}
          </button>

          {/* Divider */}
          <div className="w-px h-6 bg-slate-200 dark:bg-slate-700" />

          {/* Avatar */}
          {avatarUrl ? (
            <img
              className="w-8 h-8 rounded-full ring-2 ring-slate-200 dark:ring-slate-600 object-cover"
              src={avatarUrl}
              alt={userName || '用户'}
            />
          ) : (
            <div className="w-8 h-8 rounded-full bg-sky-100 dark:bg-sky-900/50 flex items-center justify-center ring-2 ring-slate-200 dark:ring-slate-600">
              <span className="text-[11px] font-semibold text-sky-600 dark:text-sky-300">
                {initials}
              </span>
            </div>
          )}
        </div>
      </header>
    )
  }
)

StatusBar.displayName = 'StatusBar'
export default StatusBar
