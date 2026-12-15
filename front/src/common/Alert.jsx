export default function Alert({ children, success = false }) {
  if (!children) return null
  return (
    <div
      className={'alert ' + (success ? 'alert-success' : 'alert-danger')}
      role={success ? 'status' : 'alert'}
    >
      {children}
    </div>
  )
}
