export default function Loading({ children = '화면을 준비하고 있습니다.' }) {
  return (
    <div className="page panel text-center" role="status">
      <span
        className="spinner-border spinner-border-sm me-2"
        aria-hidden="true"
      />
      {children}
    </div>
  )
}
