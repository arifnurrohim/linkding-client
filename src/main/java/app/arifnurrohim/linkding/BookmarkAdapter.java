package app.arifnurrohim.linkding;

import android.content.Context;
import android.graphics.Outline;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class BookmarkAdapter extends BaseAdapter {
    public interface Listener {
        void onOpen(Bookmark bookmark);

        void onMenu(Bookmark bookmark, View anchor);

        void onLongPress(Bookmark bookmark, View anchor);

        void onSwipeSelect(Bookmark bookmark);

        void onToggleSelection(Bookmark bookmark);
    }

    private final Context context;
    private final List<Bookmark> bookmarks;
    private final Listener listener;
    private final Catppuccin.Palette p;
    private final int accent;
    private final int blue;
    private final int green;
    private final int swipeThreshold;
    private final int touchSlop;
    private java.util.Set<Integer> selectedIds = java.util.Collections.emptySet();
    private boolean selectionMode;
    private long lastLongPressTime;
    private int lastLongPressId = -1;

    public BookmarkAdapter(Context context, List<Bookmark> bookmarks, Listener listener) {
        this.context = context;
        this.bookmarks = bookmarks;
        this.listener = listener;
        this.p = Catppuccin.current(context);
        this.accent = Catppuccin.accentColor(context);
        this.blue = p.blue;
        this.green = p.green;
        this.swipeThreshold = Ui.dp(context, 56);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setSelection(java.util.Set<Integer> ids, boolean selecting) {
        this.selectedIds = ids == null
                ? java.util.Collections.<Integer>emptySet() : ids;
        this.selectionMode = selecting;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return bookmarks.size();
    }

    @Override
    public Bookmark getItem(int position) {
        return bookmarks.get(position);
    }

    @Override
    public long getItemId(int position) {
        return bookmarks.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = createHolder();
            convertView = holder.wrapper;
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Bookmark bookmark = getItem(position);
        final ViewHolder vh = holder;

        holder.card.animate().cancel();
        holder.card.setTranslationX(0f);
        holder.card.setScaleX(1f);
        holder.card.setScaleY(1f);
        holder.swipeLeftHint.animate().cancel();
        holder.swipeRightHint.animate().cancel();
        holder.swipeLeftHint.setAlpha(0f);
        holder.swipeRightHint.setAlpha(0f);
        holder.swipeLeftHint.setScaleX(0.8f);
        holder.swipeLeftHint.setScaleY(0.8f);
        holder.swipeRightHint.setScaleX(0.8f);
        holder.swipeRightHint.setScaleY(0.8f);
        holder.boundId = bookmark.id;
        holder.swipeGeneration++;

        holder.title.setText(bookmark.displayTitle());
        holder.url.setText(bookmark.readableUrl());
        String description = bookmark.displayDescription();
        if (description.isEmpty()) {
            holder.description.setVisibility(View.GONE);
        } else {
            holder.description.setVisibility(View.VISIBLE);
            holder.description.setText(description);
        }

        if (Prefs.showFavicons(context)) {
            holder.favicon.setVisibility(View.VISIBLE);
            FaviconLoader.load(holder.favicon, bookmark.url);
        } else {
            holder.favicon.setVisibility(View.GONE);
            holder.favicon.setTag(null);
            holder.favicon.setImageDrawable(null);
        }

        holder.unreadDot.setVisibility(bookmark.unread ? View.VISIBLE : View.GONE);
        holder.tags.removeAllViews();
        if (bookmark.tags.isEmpty()) {
            holder.tags.setVisibility(View.GONE);
        } else {
            holder.tags.setVisibility(View.VISIBLE);
            int count = 0;
            for (String tag : bookmark.tags) {
                if (count++ >= 10) break;
                TextView pill = Ui.pill(context, "#" + tag, Catppuccin.withAlpha(blue, 0.16f), blue);
                LinearLayout.LayoutParams params = Ui.lp(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.rightMargin = Ui.dp(context, 6);
                params.bottomMargin = Ui.dp(context, 5);
                holder.tags.addView(pill, params);
            }
        }

        String date = bookmark.relativeDate();
        holder.date.setText(date);
        holder.date.setVisibility(date.isEmpty() ? View.GONE : View.VISIBLE);

        holder.sharedBadge.setVisibility(bookmark.shared ? View.VISIBLE : View.GONE);
        holder.archivedBadge.setVisibility(bookmark.archived ? View.VISIBLE : View.GONE);

        boolean selected = selectionMode && selectedIds.contains(bookmark.id);
        holder.card.setBackground(Ui.roundedStroke(context, p.surface0,
                selected ? accent : p.surface1, selected ? 2f : 1f, 16));
        holder.check.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
        if (selectionMode) {
            holder.check.setText(new String(Character.toChars(
                    selected ? Icons.CHECK_CIRCLE : Icons.RADIO_UNCHECKED)));
            holder.check.setTextColor(selected ? accent : p.overlay0);
        }

        holder.card.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().cancel();
                        vh.swipeLeftHint.animate().cancel();
                        vh.swipeRightHint.animate().cancel();
                        vh.swipeGeneration++;
                        v.setTranslationX(0f);
                        vh.swipeLeftHint.setAlpha(0f);
                        vh.swipeRightHint.setAlpha(0f);
                        vh.ignoreClick = false;
                        vh.downX = event.getX();
                        vh.downY = event.getY();
                        vh.swiping = false;
                        break;
                    case MotionEvent.ACTION_MOVE: {
                        float dx = event.getX() - vh.downX;
                        float dy = event.getY() - vh.downY;
                        if (!vh.swiping && Math.abs(dx) > touchSlop
                                && Math.abs(dx) > Math.abs(dy) * 1.5f) {
                            vh.swiping = true;
                            v.cancelLongPress();
                            v.getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        if (vh.swiping) {
                            float limit = v.getWidth() * 0.55f;
                            float translation = dx;
                            if (Math.abs(translation) > limit) {
                                translation = Math.signum(translation)
                                        * (limit + (Math.abs(translation) - limit) * 0.25f);
                            }
                            v.setTranslationX(translation);
                            float progress = Math.min(1f,
                                    Math.abs(translation) / (swipeThreshold * 1.4f));
                            TextView hint = translation > 0
                                    ? vh.swipeLeftHint : vh.swipeRightHint;
                            TextView other = translation > 0
                                    ? vh.swipeRightHint : vh.swipeLeftHint;
                            other.setAlpha(0f);
                            hint.setAlpha(progress);
                            float scale = 0.8f + 0.2f * progress;
                            hint.setScaleX(scale);
                            hint.setScaleY(scale);
                        }
                        break;
                    }
                    case MotionEvent.ACTION_UP: {
                        float dx = event.getX() - vh.downX;
                        float dy = event.getY() - vh.downY;
                        boolean swiped = vh.swiping
                                && Math.abs(dx) > swipeThreshold
                                && Math.abs(dx) > Math.abs(dy) * 1.5f;
                        vh.swiping = false;
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        if (swiped) {
                            vh.ignoreClick = true;
                            animateSwipeBack(v, vh, bookmark, true);
                            return true;
                        }
                        animateSwipeBack(v, vh, bookmark, false);
                        break;
                    }
                    case MotionEvent.ACTION_CANCEL:
                        vh.swiping = false;
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        animateSwipeBack(v, vh, bookmark, false);
                        break;
                }
                return false;
            }
        });
        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (vh.ignoreClick) {
                    vh.ignoreClick = false;
                    return;
                }
                if (selectionMode) {
                    listener.onToggleSelection(bookmark);
                } else {
                    listener.onOpen(bookmark);
                }
            }
        });
        holder.card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                long now = SystemClock.uptimeMillis();
                if (bookmark.id == lastLongPressId && now - lastLongPressTime < 300) {
                    return true;
                }
                lastLongPressId = bookmark.id;
                lastLongPressTime = now;
                vh.ignoreClick = true;
                if (!selectionMode) {
                    listener.onLongPress(bookmark, v);
                }
                return true;
            }
        });
        holder.more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectionMode) {
                    listener.onToggleSelection(bookmark);
                } else {
                    listener.onMenu(bookmark, v);
                }
            }
        });
        holder.card.setContentDescription(bookmark.displayTitle());
        return convertView;
    }

    private TextView swipeHint() {
        TextView hint = Ui.icon(context, Icons.CHECK_CIRCLE, 22f, accent);
        hint.setGravity(Gravity.CENTER);
        hint.setBackground(Ui.rounded(context, Catppuccin.withAlpha(accent, 0.18f), 99));
        hint.setAlpha(0f);
        hint.setScaleX(0.8f);
        hint.setScaleY(0.8f);
        return hint;
    }

    private void animateSwipeBack(final View card, final ViewHolder vh,
                                  final Bookmark bookmark, final boolean select) {
        final int generation = ++vh.swipeGeneration;
        vh.swipeLeftHint.animate().alpha(0f).setDuration(160).start();
        vh.swipeRightHint.animate().alpha(0f).setDuration(160).start();
        card.animate()
                .translationX(0f)
                .setDuration(select ? 280 : 180)
                .setInterpolator(select
                        ? new OvershootInterpolator(1.4f) : new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        vh.swipeLeftHint.setAlpha(0f);
                        vh.swipeRightHint.setAlpha(0f);
                        vh.swipeLeftHint.setScaleX(0.8f);
                        vh.swipeLeftHint.setScaleY(0.8f);
                        vh.swipeRightHint.setScaleX(0.8f);
                        vh.swipeRightHint.setScaleY(0.8f);
                        if (select && generation == vh.swipeGeneration
                                && vh.boundId == bookmark.id) {
                            listener.onSwipeSelect(bookmark);
                        }
                    }
                })
                .start();
    }

    private ViewHolder createHolder() {
        ViewHolder holder = new ViewHolder();

        holder.wrapper = new FrameLayout(context);
        holder.wrapper.setPadding(Ui.dp(context, 16), Ui.dp(context, 6),
                Ui.dp(context, 16), Ui.dp(context, 6));

        holder.card = Ui.vertical(context);
        holder.card.setBackground(Ui.roundedStroke(context, p.surface0, p.surface1, 1f, 16));
        holder.card.setPadding(Ui.dp(context, 15), Ui.dp(context, 14),
                Ui.dp(context, 13), Ui.dp(context, 12));
        holder.card.setElevation(Ui.dp(context, 1));
        Ui.ripple(holder.card, p.overlay2, 16);
        holder.card.setClickable(true);
        holder.card.setFocusable(true);

        holder.swipeLeftHint = swipeHint();
        FrameLayout.LayoutParams leftHintParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 42), Ui.dp(context, 42));
        leftHintParams.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
        holder.wrapper.addView(holder.swipeLeftHint, leftHintParams);

        holder.swipeRightHint = swipeHint();
        FrameLayout.LayoutParams rightHintParams = new FrameLayout.LayoutParams(
                Ui.dp(context, 42), Ui.dp(context, 42));
        rightHintParams.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        holder.wrapper.addView(holder.swipeRightHint, rightHintParams);

        holder.wrapper.addView(holder.card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout top = Ui.horizontal(context);

        holder.check = Ui.icon(context, Icons.RADIO_UNCHECKED, 20f, p.overlay0);
        holder.check.setGravity(Gravity.CENTER);
        holder.check.setVisibility(View.GONE);
        LinearLayout.LayoutParams checkParams = Ui.lp(Ui.dp(context, 26), Ui.dp(context, 26));
        checkParams.rightMargin = Ui.dp(context, 6);
        top.addView(holder.check, checkParams);

        holder.favicon = new ImageView(context);
        holder.favicon.setBackground(Ui.rounded(context, p.surface1, 5));
        holder.favicon.setClipToOutline(true);
        holder.favicon.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Ui.dp(context, 5));
            }
        });
        LinearLayout.LayoutParams faviconParams = Ui.lp(Ui.dp(context, 20), Ui.dp(context, 20));
        faviconParams.rightMargin = Ui.dp(context, 9);
        top.addView(holder.favicon, faviconParams);

        holder.title = Ui.text(context, "", 16f, p.text, true);
        holder.title.setSingleLine(true);
        holder.title.setEllipsize(TextUtils.TruncateAt.END);
        top.addView(holder.title, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        holder.unreadDot = new View(context);
        holder.unreadDot.setBackground(Ui.oval(context, accent));
        LinearLayout.LayoutParams dotParams = Ui.lp(Ui.dp(context, 8), Ui.dp(context, 8));
        dotParams.leftMargin = Ui.dp(context, 8);
        top.addView(holder.unreadDot, dotParams);

        holder.more = Ui.icon(context, Icons.MORE, 20f, p.overlay1);
        holder.more.setBackground(Ui.rounded(context, android.graphics.Color.TRANSPARENT, 99));
        Ui.ripple(holder.more, p.overlay2, 99);
        Ui.clickable(holder.more);
        LinearLayout.LayoutParams moreParams = Ui.lp(Ui.dp(context, 30), Ui.dp(context, 30));
        moreParams.leftMargin = Ui.dp(context, 4);
        top.addView(holder.more, moreParams);

        holder.card.addView(top, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        holder.url = Ui.text(context, "", 12f, blue, false);
        holder.url.setSingleLine(true);
        holder.url.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams urlParams = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        urlParams.topMargin = Ui.dp(context, 4);
        holder.card.addView(holder.url, urlParams);

        holder.description = Ui.text(context, "", 13f, p.subtext0, false);
        holder.description.setMaxLines(3);
        holder.description.setEllipsize(TextUtils.TruncateAt.END);
        holder.description.setLineSpacing(Ui.dp(context, 2), 1f);
        LinearLayout.LayoutParams descriptionParams = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = Ui.dp(context, 6);
        holder.card.addView(holder.description, descriptionParams);

        holder.tags = new FlowLayout(context);
        holder.tags.setSpacing(Ui.dp(context, 0), Ui.dp(context, 1));
        LinearLayout.LayoutParams tagsParams = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tagsParams.topMargin = Ui.dp(context, 7);
        holder.card.addView(holder.tags, tagsParams);

        LinearLayout bottom = Ui.horizontal(context);
        LinearLayout.LayoutParams bottomParams = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        bottomParams.topMargin = Ui.dp(context, 8);
        holder.card.addView(bottom, bottomParams);

        holder.date = Ui.text(context, "", 11f, p.overlay1, false);
        bottom.addView(holder.date, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        holder.archivedBadge = Ui.pill(context, "archived",
                Catppuccin.withAlpha(p.overlay1, 0.18f), p.overlay2);
        LinearLayout.LayoutParams archivedParams = Ui.lp(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        archivedParams.leftMargin = Ui.dp(context, 6);
        bottom.addView(holder.archivedBadge, archivedParams);

        holder.sharedBadge = Ui.pill(context, "shared",
                Catppuccin.withAlpha(green, 0.16f), green);
        LinearLayout.LayoutParams sharedParams = Ui.lp(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sharedParams.leftMargin = Ui.dp(context, 6);
        bottom.addView(holder.sharedBadge, sharedParams);

        return holder;
    }

    static class ViewHolder {
        FrameLayout wrapper;
        LinearLayout card;
        TextView check;
        ImageView favicon;
        TextView title;
        View unreadDot;
        TextView more;
        TextView url;
        TextView description;
        FlowLayout tags;
        TextView date;
        TextView archivedBadge;
        TextView sharedBadge;
        TextView swipeLeftHint;
        TextView swipeRightHint;
        int boundId;
        int swipeGeneration;
        boolean ignoreClick;
        float downX;
        float downY;
        boolean swiping;
    }
}
