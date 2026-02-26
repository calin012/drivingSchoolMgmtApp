// Light “pop” animation when clicking buttons
document.addEventListener("click", (e) => {
  const btn = e.target.closest(".btn");
  if(!btn) return;
  btn.animate(
    [{transform:"translateY(-1px) scale(1)"},{transform:"translateY(0px) scale(0.98)"},{transform:"translateY(-1px) scale(1)"}],
    {duration:180, easing:"ease-out"}
  );
});
