'use client';

import { useState, useEffect } from 'react';
import { useParams } from 'next/navigation';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Textarea } from '@/components/ui/textarea';
import { Heart, MessageCircle, Share2, Eye, Clock, User } from 'lucide-react';

interface Blog {
  contentId: string;
  slug: string;
  title: string;
  contentType: string;
  status: string;
  authorId: string;
  excerpt: string;
  content: string;
  featuredImage: string;
  tags: string[];
  categories: string[];
  metaData: {
    readingTime: string;
    difficulty: string;
    prerequisites: string[];
  };
  viewCount: number;
  likeCount: number;
  commentCount: number;
  shareCount: number;
  isFeatured: boolean;
  isPublic: boolean;
  publishedAt: string;
}

interface Comment {
  interactionId: string;
  interactionContent: string;
  createdAt: string;
  userId: string;
}

export default function BlogPage() {
  const params = useParams();
  const slug = params.slug as string;
  
  const [blog, setBlog] = useState<Blog | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [newComment, setNewComment] = useState('');
  const [isLiked, setIsLiked] = useState(false);
  const [likeCount, setLikeCount] = useState(0);

  useEffect(() => {
    if (slug) {
      fetchBlog();
    }
  }, [slug]);

  const fetchBlog = async () => {
    try {
      setLoading(true);
      const response = await fetch(`/api/blogs/${slug}`);
      
      if (!response.ok) {
        if (response.status === 404) {
          setError('Blog not found');
        } else {
          setError('Failed to load blog');
        }
        return;
      }
      
      const blogData = await response.json();
      setBlog(blogData);
      setLikeCount(blogData.likeCount);
      
      // Fetch comments
      const commentsResponse = await fetch(`/api/blogs/${blogData.contentId}/interactions?interactionType=COMMENT`);
      if (commentsResponse.ok) {
        const commentsData = await commentsResponse.json();
        setComments(commentsData);
      }
      
    } catch (err) {
      setError('Failed to load blog');
    } finally {
      setLoading(false);
    }
  };

  const handleLike = async () => {
    if (!blog) return;
    
    try {
      const response = await fetch(`/api/blogs/${blog.contentId}/like`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (response.ok) {
        setIsLiked(!isLiked);
        setLikeCount(prev => isLiked ? prev - 1 : prev + 1);
      }
    } catch (err) {
      console.error('Failed to like blog:', err);
    }
  };

  const handleComment = async () => {
    if (!blog || !newComment.trim()) return;
    
    try {
      const response = await fetch(`/api/blogs/${blog.contentId}/comment`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ comment: newComment }),
      });
      
      if (response.ok) {
        setNewComment('');
        // Refresh comments
        const commentsResponse = await fetch(`/api/blogs/${blog.contentId}/interactions?interactionType=COMMENT`);
        if (commentsResponse.ok) {
          const commentsData = await commentsResponse.json();
          setComments(commentsData);
        }
      }
    } catch (err) {
      console.error('Failed to add comment:', err);
    }
  };

  const handleShare = async (platform: string) => {
    if (!blog) return;
    
    try {
      const response = await fetch(`/api/blogs/${blog.contentId}/share`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ platform }),
      });
      
      if (response.ok) {
        // Open share dialog
        const url = window.location.href;
        const text = blog.title;
        
        if (platform === 'twitter') {
          window.open(`https://twitter.com/intent/tweet?text=${encodeURIComponent(text)}&url=${encodeURIComponent(url)}`, '_blank');
        } else if (platform === 'linkedin') {
          window.open(`https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(url)}`, '_blank');
        } else if (platform === 'facebook') {
          window.open(`https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(url)}`, '_blank');
        }
      }
    } catch (err) {
      console.error('Failed to share blog:', err);
    }
  };

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="animate-pulse">
          <div className="h-8 bg-gray-200 rounded w-3/4 mb-4"></div>
          <div className="h-4 bg-gray-200 rounded w-1/2 mb-8"></div>
          <div className="h-64 bg-gray-200 rounded mb-8"></div>
          <div className="space-y-4">
            <div className="h-4 bg-gray-200 rounded"></div>
            <div className="h-4 bg-gray-200 rounded"></div>
            <div className="h-4 bg-gray-200 rounded w-5/6"></div>
          </div>
        </div>
      </div>
    );
  }

  if (error || !blog) {
    return (
      <div className="container mx-auto px-4 py-8">
        <Card>
          <CardContent className="text-center py-12">
            <h1 className="text-2xl font-bold text-gray-900 mb-4">
              {error || 'Blog not found'}
            </h1>
            <p className="text-gray-600 mb-6">
              The blog you're looking for might not exist or has been removed.
            </p>
            <Button onClick={() => window.history.back()}>
              Go Back
            </Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8 max-w-4xl">
      {/* Blog Header */}
      <Card className="mb-8">
        <CardHeader className="pb-4">
          <div className="flex flex-wrap gap-2 mb-4">
            {blog.categories.map((category, index) => (
              <Badge key={index} variant="secondary">
                {category}
              </Badge>
            ))}
            {blog.isFeatured && (
              <Badge variant="default">Featured</Badge>
            )}
          </div>
          
          <h1 className="text-4xl font-bold text-gray-900 mb-4">
            {blog.title}
          </h1>
          
          <p className="text-lg text-gray-600 mb-6">
            {blog.excerpt}
          </p>
          
          <div className="flex flex-wrap items-center gap-4 text-sm text-gray-500">
            <div className="flex items-center gap-1">
              <User className="w-4 h-4" />
              <span>Dhamodaran</span>
            </div>
            <div className="flex items-center gap-1">
              <Clock className="w-4 h-4" />
              <span>{blog.metaData.readingTime}</span>
            </div>
            <div className="flex items-center gap-1">
              <Eye className="w-4 h-4" />
              <span>{blog.viewCount} views</span>
            </div>
            <div className="flex items-center gap-1">
              <Heart className="w-4 h-4" />
              <span>{likeCount} likes</span>
            </div>
            <div className="flex items-center gap-1">
              <MessageCircle className="w-4 h-4" />
              <span>{blog.commentCount} comments</span>
            </div>
          </div>
        </CardHeader>
        
        {blog.featuredImage && (
          <div className="px-6 pb-6">
            <img
              src={blog.featuredImage}
              alt={blog.title}
              className="w-full h-64 object-cover rounded-lg"
            />
          </div>
        )}
      </Card>

      {/* Blog Content */}
      <Card className="mb-8">
        <CardContent className="pt-6">
          <div className="prose prose-lg max-w-none">
            <div dangerouslySetInnerHTML={{ __html: blog.content.replace(/\n/g, '<br />') }} />
          </div>
          
          <div className="flex flex-wrap gap-2 mt-8 pt-6 border-t">
            {blog.tags.map((tag, index) => (
              <Badge key={index} variant="outline">
                #{tag}
              </Badge>
            ))}
          </div>
        </CardContent>
      </Card>

      {/* Interaction Buttons */}
      <Card className="mb-8">
        <CardContent className="pt-6">
          <div className="flex flex-wrap gap-4">
            <Button
              variant={isLiked ? "default" : "outline"}
              onClick={handleLike}
              className="flex items-center gap-2"
            >
              <Heart className={`w-4 h-4 ${isLiked ? 'fill-current' : ''}`} />
              {likeCount} Likes
            </Button>
            
            <Button
              variant="outline"
              onClick={() => document.getElementById('comments-section')?.scrollIntoView()}
              className="flex items-center gap-2"
            >
              <MessageCircle className="w-4 h-4" />
              {blog.commentCount} Comments
            </Button>
            
            <Button
              variant="outline"
              onClick={() => handleShare('twitter')}
              className="flex items-center gap-2"
            >
              <Share2 className="w-4 h-4" />
              Share
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Comments Section */}
      <Card id="comments-section">
        <CardHeader>
          <h2 className="text-2xl font-bold">Comments ({comments.length})</h2>
        </CardHeader>
        <CardContent>
          {/* Add Comment */}
          <div className="mb-6">
            <Textarea
              placeholder="Write a comment..."
              value={newComment}
              onChange={(e) => setNewComment(e.target.value)}
              className="mb-4"
              rows={3}
            />
            <Button onClick={handleComment} disabled={!newComment.trim()}>
              Post Comment
            </Button>
          </div>
          
          <Separator className="mb-6" />
          
          {/* Comments List */}
          <div className="space-y-4">
            {comments.map((comment) => (
              <div key={comment.interactionId} className="bg-gray-50 p-4 rounded-lg">
                <div className="flex items-center gap-2 mb-2">
                  <div className="w-8 h-8 bg-green-600 rounded-full flex items-center justify-center text-white font-bold">
                    D
                  </div>
                  <div>
                    <p className="font-semibold">Dhamodaran</p>
                    <p className="text-sm text-gray-500">
                      {new Date(comment.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
                <p className="text-gray-700">{comment.interactionContent}</p>
              </div>
            ))}
            
            {comments.length === 0 && (
              <p className="text-center text-gray-500 py-8">
                No comments yet. Be the first to comment!
              </p>
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
