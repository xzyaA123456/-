import { HTMLAttributes, forwardRef, ReactNode } from 'react'

interface ColumnProps extends HTMLAttributes<HTMLDivElement> {
  title: string
  count?: number
  accent?: 'slate' | 'sky' | 'amber' | 'emerald' | 'rose'
  children?: ReactNode
}

const accentBar: Record<string, string> = {
  slate:   'bg-slate-400 dark:bg-slate-500',
  sky:     'bg-sky-400 dark:bg-sky-500',
  amber:   'bg-amber-400 dark:bg-amber-500',
  emerald: 'bg-emerald-400 dark:bg-emerald-500',
  rose:    'bg-rose-400 dark:bg-rose-500',
}

const accentText: Record<string, string> = {
  slate:   'text-slate-600 dark:text-slate-300',
  sky:     'text-sky-600 dark:text-sky-300',
  amber:   'text-amber-600 dark:text-amber-300',
  emerald: 'text-emerald-600 dark:text-emerald-300',
  rose:    'text-rose-600 dark:text-rose-300',
}

const Column = forwardRef<HTMLDivElement, ColumnProps>(
  ({ title, count, accent = 'slate', children, className = '', ...rest }, ref) => {
    return (
      <div
        ref={ref}
        className={[
          'flex flex-col bg-slate-50/60 dark:bg-slate-900/40 rounded-2xl',
          'border border-slate-200/60 dark:border-slate-700/50',
          'backdrop-blur-sm',
          'h-full',
          className,
        ].join(' ')}
        {...rest}
      >
        {/* Header */}
        <div className="flex items-center gap-2.5 px-4 pt-4 pb-3 border-b border-slate-200/60 dark:border-slate-700/50">
          <div className={`w-1 h-5 rounded-full ${accentBar[accent]}`} />
          <h2 className={`text-sm font-semibold ${accentText[accent]}`}>{title}</h2>
          {count !== undefined && (
            <span className="ml-auto inline-flex items-center justify-center min-w-[20px] h-5 px-1.5 rounded-full bg-slate-200/70 dark:bg-slate-700/70 text-[11px] font-medium text-slate-500 dark:text-slate-400 tabular-nums">
              {count}
            </span>
          )}
        </div>

        {/* Task list */}
        <div className="flex-1 overflow-y-auto p-3 space-y-2.5">
          {children}
        </div>

        {/* Drop zone hint */}
        <div className="px-4 pb-3 pt-1">
          <div className="rounded-lg border-2 border-dashed border-slate-300/40 dark:border-slate-600/30 py-2 text-center text-[11px] text-slate-400 dark:text-slate-500 transition-colors hover:border-slate-400/50 dark:hover:border-slate-500/50">
            + 拖拽任务到此处
          </div>
        </div>
      </div>
    )
  }
)

Column.displayName = 'Column'
export default Column
