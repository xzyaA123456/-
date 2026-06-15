import { HTMLAttributes, forwardRef } from 'react'

interface Tag {
  label: string
  color: 'blue' | 'amber' | 'emerald' | 'rose' | 'purple'
}

interface TaskCardProps extends HTMLAttributes<HTMLDivElement> {
  title: string
  description?: string
  tags?: Tag[]
  priority: 'low' | 'medium' | 'high' | 'urgent'
}

const priorityConfig: Record<
  string,
  { label: string; bar: string; dot: string }
> = {
  low:    { label: '低', bar: 'bg-slate-300 dark:bg-slate-600', dot: 'bg-slate-400' },
  medium: { label: '中', bar: 'bg-amber-400',                 dot: 'bg-amber-500' },
  high:   { label: '高', bar: 'bg-orange-500',                dot: 'bg-orange-500' },
  urgent: { label: '紧急', bar: 'bg-rose-500',                dot: 'bg-rose-500' },
}

const tagColorMap: Record<string, string> = {
  blue:    'bg-blue-100 text-blue-700 dark:bg-blue-900/40 dark:text-blue-300',
  amber:   'bg-amber-100 text-amber-700 dark:bg-amber-900/40 dark:text-amber-300',
  emerald: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300',
  rose:    'bg-rose-100 text-rose-700 dark:bg-rose-900/40 dark:text-rose-300',
  purple:  'bg-purple-100 text-purple-700 dark:bg-purple-900/40 dark:text-purple-300',
}

const TaskCard = forwardRef<HTMLDivElement, TaskCardProps>(
  ({ title, description, tags, priority, className = '', ...rest }, ref) => {
    const p = priorityConfig[priority]

    return (
      <div
        ref={ref}
        className={[
          'group relative bg-white dark:bg-slate-800 rounded-xl border border-slate-200 dark:border-slate-700',
          'shadow-sm hover:shadow-lg dark:shadow-slate-900/10 dark:hover:shadow-slate-900/30',
          'transition-all duration-300 ease-out',
          'hover:-translate-y-1 hover:border-slate-300 dark:hover:border-slate-600',
          'cursor-pointer',
          'overflow-hidden',
          className,
        ].join(' ')}
        {...rest}
      >
        {/* Priority accent bar */}
        <div className={`absolute top-0 left-0 w-1 h-full ${p.bar} rounded-l-xl`} />

        <div className="pl-4 pr-4 py-3.5">
          {/* Header: title + priority dot */}
          <div className="flex items-start justify-between gap-2">
            <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100 leading-snug line-clamp-2">
              {title}
            </h3>
            <span className={`shrink-0 w-2 h-2 rounded-full mt-1.5 ${p.dot}`} title={p.label} />
          </div>

          {/* Description */}
          {description && (
            <p className="mt-1.5 text-xs text-slate-500 dark:text-slate-400 line-clamp-2 leading-relaxed">
              {description}
            </p>
          )}

          {/* Tags */}
          {tags && tags.length > 0 && (
            <div className="mt-3 flex flex-wrap gap-1.5">
              {tags.map((tag, i) => (
                <span
                  key={i}
                  className={[
                    'inline-block px-2 py-0.5 rounded text-[11px] font-medium leading-normal',
                    tagColorMap[tag.color] || tagColorMap.blue,
                  ].join(' ')}
                >
                  {tag.label}
                </span>
              ))}
            </div>
          )}
        </div>
      </div>
    )
  }
)

TaskCard.displayName = 'TaskCard'
export default TaskCard
