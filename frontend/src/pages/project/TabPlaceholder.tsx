type Props = { title: string }

// 아직 안 만든 탭에 잠깐 보여줄 화면
function TabPlaceholder({ title }: Props) {
  return (
    <div className="tab-placeholder">
      <strong>{title}</strong>
      다음 단계에서 만들 예정이에요.
    </div>
  )
}

export default TabPlaceholder